<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getTrashList, restoreNote, forceDeleteNote, clearTrash } from '../api/note'
import { ElMessageBox, ElMessage } from 'element-plus'
import { ArrowLeft, Delete, RefreshLeft, DeleteFilled } from '@element-plus/icons-vue'

const router = useRouter()
const trashNotes = ref([])
const loading = ref(false)
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(20)

onMounted(() => fetchTrash())

async function fetchTrash(pageNum = 1) {
  loading.value = true
  currentPage.value = pageNum
  try {
    const res = await getTrashList({ pageNum, pageSize: pageSize.value })
    trashNotes.value = res.data.records || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

async function handleRestore(note) {
  await ElMessageBox.confirm('确定恢复该笔记？', '确认恢复', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'info'
  })
  await restoreNote(note.id)
  ElMessage.success('笔记已恢复')
  await fetchTrash(currentPage.value)
}

async function handleForceDelete(note) {
  await ElMessageBox.confirm('彻底删除后无法恢复，确定？', '警告', {
    confirmButtonText: '确定删除',
    cancelButtonText: '取消',
    type: 'warning'
  })
  await forceDeleteNote(note.id)
  await fetchTrash(currentPage.value)
}

async function handleClearTrash() {
  if (trashNotes.value.length === 0) {
    ElMessage.info('回收站已为空')
    return
  }
  await ElMessageBox.confirm('确定清空回收站？所有内容将无法恢复！', '清空回收站', {
    confirmButtonText: '确定清空',
    cancelButtonText: '取消',
    type: 'error'
  })
  await clearTrash()
  ElMessage.success('回收站已清空')
  await fetchTrash()
}

function formatDate(dateStr) {
  if (!dateStr) return ''
  return new Date(dateStr).toLocaleString('zh-CN')
}

function getPreview(text) {
  if (!text) return '空白笔记'
  return text.length > 100 ? text.substring(0, 100) + '...' : text
}

function handlePageChange(page) {
  fetchTrash(page)
}
</script>

<template>
  <div class="trash-container">
    <!-- 顶部栏 -->
    <div class="trash-header">
      <div class="header-left">
        <el-button :icon="ArrowLeft" text @click="router.push('/')">返回</el-button>
        <h2>🗑 回收站</h2>
        <span class="trash-count">共 {{ total }} 条已删除笔记</span>
      </div>
      <el-button
        type="danger"
        :icon="DeleteFilled"
        @click="handleClearTrash"
        :disabled="trashNotes.length === 0"
      >
        清空回收站
      </el-button>
    </div>

    <!-- 笔记列表 -->
    <div class="trash-list" v-loading="loading">
      <div v-if="trashNotes.length === 0 && !loading" class="empty-state">
        <p>🎉 回收站为空</p>
      </div>

      <div v-for="note in trashNotes" :key="note.id" class="trash-item">
        <div class="trash-item-info">
          <div class="trash-item-title">{{ note.title || '无标题' }}</div>
          <div class="trash-item-preview">{{ getPreview(note.plainText) }}</div>
          <div class="trash-item-meta">
            <span>删除时间：{{ formatDate(note.deletedAt) }}</span>
            <span v-if="note.notebookName">来自：{{ note.notebookName }}</span>
          </div>
        </div>
        <div class="trash-item-actions">
          <el-button :icon="RefreshLeft" size="small" type="primary" @click="handleRestore(note)">
            恢复
          </el-button>
          <el-button :icon="Delete" size="small" type="danger" @click="handleForceDelete(note)">
            彻底删除
          </el-button>
        </div>
      </div>
    </div>

    <!-- 分页 -->
    <div class="trash-pagination" v-if="total > pageSize">
      <el-pagination
        layout="prev, pager, next"
        :total="total"
        :page-size="pageSize"
        :current-page="currentPage"
        @current-change="handlePageChange"
      />
    </div>
  </div>
</template>

<style scoped>
.trash-container {
  height: 100vh;
  display: flex;
  flex-direction: column;
  background: #f5f6f7;
}

.trash-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 24px;
  background: #fff;
  border-bottom: 1px solid #e4e7ed;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.header-left h2 {
  font-size: 18px;
}

.trash-count {
  font-size: 13px;
  color: #909399;
}

.trash-list {
  flex: 1;
  overflow-y: auto;
  padding: 16px 24px;
  max-width: 900px;
  margin: 0 auto;
  width: 100%;
}

.empty-state {
  text-align: center;
  padding: 80px 0;
  font-size: 18px;
  color: #909399;
}

.trash-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 20px;
  margin-bottom: 8px;
  background: #fff;
  border-radius: 8px;
  border: 1px solid #ebeef5;
  transition: all 0.2s;
}

.trash-item:hover {
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.trash-item-info {
  flex: 1;
  min-width: 0;
}

.trash-item-title {
  font-size: 15px;
  font-weight: 500;
  color: #303133;
  margin-bottom: 4px;
}

.trash-item-preview {
  font-size: 13px;
  color: #909399;
  margin-bottom: 6px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.trash-item-meta {
  display: flex;
  gap: 16px;
  font-size: 12px;
  color: #c0c4cc;
}

.trash-item-actions {
  display: flex;
  gap: 8px;
  flex-shrink: 0;
  margin-left: 16px;
}

.trash-pagination {
  display: flex;
  justify-content: center;
  padding: 12px;
  background: #fff;
  border-top: 1px solid #e4e7ed;
}
</style>
