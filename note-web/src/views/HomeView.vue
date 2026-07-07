<script setup>
import { ref } from 'vue'
import Sidebar from '../components/Sidebar.vue'
import NoteList from '../components/NoteList.vue'
import NoteEditor from '../components/NoteEditor.vue'
import { useNoteStore } from '../stores/noteStore'
import { ElMessageBox, ElMessage } from 'element-plus'

const noteStore = useNoteStore()

// 编辑器
const editorVisible = ref(false)
const editingNote = ref(null)

function handleSelectNote(note) {
  // 选中后详情显示在右侧
}

function handleCreateNote() {
  editingNote.value = null
  editorVisible.value = true
}

function handleEditNote(note) {
  editingNote.value = note
  editorVisible.value = true
}

async function handleSaveNote(data) {
  if (data.id) {
    await noteStore.editNote(data)
  } else {
    await noteStore.addNote(data)
  }
  editorVisible.value = false
  // 刷新当前笔记详情
  if (data.id) {
    noteStore.currentNote = null
  }
}

async function handleDeleteCurrentNote() {
  if (!noteStore.currentNote) return
  await ElMessageBox.confirm('确定删除该笔记？', '确认删除', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })
  await noteStore.removeNote(noteStore.currentNote.id)
}

function formatDate(dateStr) {
  if (!dateStr) return ''
  const d = new Date(dateStr)
  return d.toLocaleString('zh-CN')
}
</script>

<template>
  <div class="home-container">
    <!-- 左侧栏 -->
    <Sidebar />

    <!-- 中间笔记列表 -->
    <NoteList
      @select-note="handleSelectNote"
      @create-note="handleCreateNote"
      @edit-note="handleEditNote"
    />

    <!-- 右侧笔记详情区 -->
    <div class="detail-panel">
      <div v-if="!noteStore.currentNote" class="detail-empty">
        <div class="empty-icon">📝</div>
        <p>选择一条笔记查看详情</p>
        <el-button type="primary" @click="handleCreateNote">创建新笔记</el-button>
      </div>

      <div v-else class="detail-content" v-loading="noteStore.loading">
        <div class="detail-header">
          <div class="detail-title-row">
            <h2>{{ noteStore.currentNote.title || '无标题' }}</h2>
            <div class="detail-actions">
              <el-button size="small" @click="handleEditNote(noteStore.currentNote)">编辑</el-button>
              <el-button size="small" type="danger" @click="handleDeleteCurrentNote">删除</el-button>
            </div>
          </div>
          <div class="detail-meta">
            <span v-if="noteStore.currentNote.notebookName">
              📒 {{ noteStore.currentNote.notebookName }}
            </span>
            <span>🕐 {{ formatDate(noteStore.currentNote.updatedAt) }}</span>
            <span v-if="noteStore.currentNote.isPinned">📌 已置顶</span>
          </div>
          <div v-if="noteStore.currentNote.tags && noteStore.currentNote.tags.length > 0" class="detail-tags">
            <el-tag
              v-for="tag in noteStore.currentNote.tags"
              :key="tag.id"
              :color="tag.color"
              size="small"
              effect="dark"
            >{{ tag.name }}</el-tag>
          </div>
        </div>
        <div class="detail-body" v-html="noteStore.currentNote.content || '<p style=\'color:#909399\'>空白笔记</p>'"></div>
      </div>
    </div>

    <!-- 笔记编辑器弹窗 -->
    <NoteEditor
      :visible="editorVisible"
      :note="editingNote"
      @close="editorVisible = false"
      @save="handleSaveNote"
    />
  </div>
</template>

<style scoped>
.home-container {
  height: 100vh;
  display: flex;
  overflow: hidden;
}

.detail-panel {
  flex: 1;
  height: 100%;
  overflow-y: auto;
  background: #fff;
}

.detail-empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  color: #909399;
  gap: 12px;
}

.empty-icon {
  font-size: 64px;
  opacity: 0.5;
}

.detail-empty p {
  font-size: 15px;
}

.detail-content {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.detail-header {
  padding: 24px 32px 16px;
  border-bottom: 1px solid #ebeef5;
}

.detail-title-row {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  margin-bottom: 10px;
}

.detail-title-row h2 {
  font-size: 22px;
  color: #303133;
  word-break: break-all;
}

.detail-actions {
  display: flex;
  gap: 8px;
  flex-shrink: 0;
}

.detail-meta {
  display: flex;
  gap: 16px;
  font-size: 13px;
  color: #909399;
  margin-bottom: 8px;
}

.detail-tags {
  display: flex;
  gap: 6px;
  flex-wrap: wrap;
}

.detail-body {
  flex: 1;
  padding: 24px 32px;
  font-size: 15px;
  line-height: 1.8;
  color: #303133;
  overflow-y: auto;
}

.detail-body :deep(img) {
  max-width: 100%;
  border-radius: 6px;
}

.detail-body :deep(blockquote) {
  border-left: 4px solid #409eff;
  padding-left: 16px;
  color: #606266;
  margin: 12px 0;
}

.detail-body :deep(pre) {
  background: #f5f7fa;
  padding: 16px;
  border-radius: 6px;
  overflow-x: auto;
}
</style>
