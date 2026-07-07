<script setup>
import { ref, watch } from 'vue'
import { useNoteStore } from '../stores/noteStore'
import { Plus, Search, Clock } from '@element-plus/icons-vue'
import { ElMessageBox } from 'element-plus'

const emit = defineEmits(['select-note', 'create-note', 'edit-note'])
const noteStore = useNoteStore()
const searchKeyword = ref('')

let searchTimer = null
function onSearchInput(val) {
  clearTimeout(searchTimer)
  searchTimer = setTimeout(() => {
    noteStore.setFilter({ keyword: val || '' })
  }, 300)
}

function selectNote(note) {
  noteStore.fetchNoteDetail(note.id)
  emit('select-note', note)
}

function handleCreate() {
  emit('create-note')
}

function handleEdit(note) {
  emit('edit-note', note)
}

async function handleDelete(note) {
  await ElMessageBox.confirm('确定删除该笔记？删除后可到回收站恢复。', '确认删除', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })
  await noteStore.removeNote(note.id)
}

async function handlePin(note) {
  await noteStore.pinNote(note.id)
}

function formatDate(dateStr) {
  if (!dateStr) return ''
  const d = new Date(dateStr)
  const now = new Date()
  const diff = now - d
  if (diff < 60000) return '刚刚'
  if (diff < 3600000) return Math.floor(diff / 60000) + '分钟前'
  if (diff < 86400000) return Math.floor(diff / 3600000) + '小时前'
  if (d.getFullYear() === now.getFullYear()) {
    return `${d.getMonth() + 1}月${d.getDate()}日`
  }
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
}

function getPreview(text) {
  if (!text) return '空白笔记'
  return text.length > 80 ? text.substring(0, 80) + '...' : text
}

// 分页
function handlePageChange(page) {
  noteStore.fetchNotes(page)
}
</script>

<template>
  <div class="note-list-panel">
    <!-- 搜索框 -->
    <div class="search-bar">
      <el-input
        v-model="searchKeyword"
        placeholder="搜索笔记..."
        :prefix-icon="Search"
        clearable
        @input="onSearchInput"
      />
    </div>

    <!-- 操作栏 -->
    <div class="list-toolbar">
      <span class="note-count">共 {{ noteStore.total }} 条笔记</span>
      <el-button type="primary" :icon="Plus" size="small" @click="handleCreate">
        新建笔记
      </el-button>
    </div>

    <!-- 笔记列表 -->
    <div class="note-items" v-loading="noteStore.loading">
      <div v-if="noteStore.notes.length === 0 && !noteStore.loading" class="empty-state">
        <p>暂无笔记</p>
        <el-button type="primary" @click="handleCreate">创建第一篇笔记</el-button>
      </div>

      <div
        v-for="note in noteStore.notes"
        :key="note.id"
        class="note-item"
        :class="{ pinned: note.isPinned }"
        @click="selectNote(note)"
        @dblclick="handleEdit(note)"
      >
        <div class="note-item-header">
          <span class="note-title">
            <span v-if="note.isPinned" class="pin-icon">📌</span>
            {{ note.title || '无标题' }}
          </span>
          <span class="note-actions" @click.stop>
            <el-button size="small" text @click="handlePin(note)" title="置顶">
              📌
            </el-button>
            <el-button size="small" text type="danger" @click="handleDelete(note)" title="删除">
              🗑
            </el-button>
          </span>
        </div>
        <div class="note-preview">{{ getPreview(note.plainText) }}</div>
        <div class="note-meta">
          <span class="note-date"><el-icon><Clock /></el-icon> {{ formatDate(note.updatedAt) }}</span>
          <span v-if="note.tags && note.tags.length > 0" class="note-tags">
            <span
              v-for="tag in note.tags"
              :key="tag.id"
              class="mini-tag"
              :style="{ background: tag.color }"
            >{{ tag.name }}</span>
          </span>
        </div>
      </div>
    </div>

    <!-- 分页 -->
    <div class="list-pagination" v-if="noteStore.total > noteStore.pageSize">
      <el-pagination
        small
        layout="prev, pager, next"
        :total="noteStore.total"
        :page-size="noteStore.pageSize"
        :current-page="noteStore.currentPage"
        @current-change="handlePageChange"
      />
    </div>
  </div>
</template>

<style scoped>
.note-list-panel {
  width: 320px;
  height: 100%;
  background: #fff;
  border-right: 1px solid #e4e7ed;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.search-bar {
  padding: 12px;
}

.list-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 12px 8px;
}

.note-count {
  font-size: 12px;
  color: #909399;
}

.note-items {
  flex: 1;
  overflow-y: auto;
  padding: 0 8px;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px 20px;
  color: #909399;
  gap: 12px;
}

.note-item {
  padding: 12px;
  margin-bottom: 4px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.15s;
  border: 1px solid transparent;
}

.note-item:hover {
  background: #f5f7fa;
  border-color: #e4e7ed;
}

.note-item:active {
  background: #ecf5ff;
}

.note-item.pinned {
  background: #fffbe6;
}

.note-item-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 6px;
}

.note-title {
  font-size: 14px;
  font-weight: 500;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  flex: 1;
}

.pin-icon {
  margin-right: 4px;
}

.note-actions {
  display: none;
  gap: 2px;
  flex-shrink: 0;
}

.note-item:hover .note-actions {
  display: flex;
}

.note-preview {
  font-size: 13px;
  color: #909399;
  line-height: 1.5;
  overflow: hidden;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  margin-bottom: 6px;
}

.note-meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-size: 11px;
  color: #c0c4cc;
  gap: 8px;
}

.note-date {
  display: flex;
  align-items: center;
  gap: 4px;
  flex-shrink: 0;
}

.note-tags {
  display: flex;
  gap: 4px;
  overflow: hidden;
}

.mini-tag {
  padding: 1px 6px;
  border-radius: 3px;
  font-size: 10px;
  color: #fff;
  white-space: nowrap;
}

.list-pagination {
  padding: 8px 12px;
  display: flex;
  justify-content: center;
  border-top: 1px solid #ebeef5;
}
</style>
