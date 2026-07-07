<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useNotebookStore } from '../stores/notebookStore'
import { useNoteStore } from '../stores/noteStore'
import { getTagList, createTag, deleteTag } from '../api/tag'
import { ElMessageBox, ElMessage } from 'element-plus'
import { Plus, Edit, Delete, Collection, PriceTag, DeleteFilled } from '@element-plus/icons-vue'

const router = useRouter()
const notebookStore = useNotebookStore()
const noteStore = useNoteStore()

const tags = ref([])
const activeNotebookId = ref(null)
const activeTagId = ref(null)

onMounted(() => {
  notebookStore.fetchNotebooks()
  fetchTags()
  noteStore.fetchNotes()
})

async function fetchTags() {
  const res = await getTagList()
  tags.value = res.data
}

function selectNotebook(id) {
  activeNotebookId.value = id
  activeTagId.value = null
  noteStore.setFilter({ notebookId: id, tagId: null, keyword: '' })
}

function selectAllNotes() {
  activeNotebookId.value = null
  activeTagId.value = null
  noteStore.setFilter({ notebookId: null, tagId: null, keyword: '' })
}

function selectTag(tagId) {
  activeTagId.value = tagId
  activeNotebookId.value = null
  noteStore.setFilter({ notebookId: null, tagId, keyword: '' })
}

// ============ 笔记本弹窗 ============
const notebookDialogVisible = ref(false)
const notebookForm = ref({ id: null, name: '', description: '' })
const isEditNotebook = ref(false)

function openAddNotebook() {
  isEditNotebook.value = false
  notebookForm.value = { id: null, name: '', description: '' }
  notebookDialogVisible.value = true
}

function openEditNotebook(nb) {
  isEditNotebook.value = true
  notebookForm.value = { id: nb.id, name: nb.name, description: nb.description }
  notebookDialogVisible.value = true
}

async function handleNotebookSubmit() {
  if (!notebookForm.value.name.trim()) {
    ElMessage.warning('请输入笔记本名称')
    return
  }
  if (isEditNotebook.value) {
    await notebookStore.editNotebook(notebookForm.value)
  } else {
    await notebookStore.addNotebook(notebookForm.value)
  }
  notebookDialogVisible.value = false
}

async function handleDeleteNotebook(nb) {
  if (nb.id === 1) {
    ElMessage.warning('不能删除默认笔记本')
    return
  }
  await ElMessageBox.confirm('删除笔记本后，其中的笔记将移到默认笔记本，确定删除？', '确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })
  await notebookStore.removeNotebook(nb.id)
  if (activeNotebookId.value === nb.id) {
    selectAllNotes()
  }
}

// ============ 标签弹窗 ============
const tagDialogVisible = ref(false)
const tagForm = ref({ id: null, name: '', color: '#409EFF' })
const isEditTag = ref(false)
const colorOptions = ['#409EFF', '#67C23A', '#E6A23C', '#F56C6C', '#909399', '#B37FEB', '#00D4AA', '#FF6B6B']

function openAddTag() {
  isEditTag.value = false
  tagForm.value = { id: null, name: '', color: '#409EFF' }
  tagDialogVisible.value = true
}

function openEditTag(tag) {
  isEditTag.value = true
  tagForm.value = { id: tag.id, name: tag.name, color: tag.color }
  tagDialogVisible.value = true
}

async function handleTagSubmit() {
  if (!tagForm.value.name.trim()) {
    ElMessage.warning('请输入标签名称')
    return
  }
  if (isEditTag.value) {
    await updateTag(tagForm.value)
    ElMessage.success('标签更新成功')
  } else {
    await createTag(tagForm.value)
    ElMessage.success('标签创建成功')
  }
  tagDialogVisible.value = false
  await fetchTags()
}

async function handleDeleteTag(tag) {
  await ElMessageBox.confirm('确定删除该标签？', '确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })
  await deleteTag(tag.id)
  ElMessage.success('标签已删除')
  if (activeTagId.value === tag.id) {
    selectAllNotes()
  }
  await fetchTags()
}
</script>

<template>
  <div class="sidebar">
    <!-- 全部笔记 -->
    <div class="sidebar-header">
      <h3>📒 记事本</h3>
    </div>

    <div class="sidebar-section">
      <div
        class="sidebar-item all-notes"
        :class="{ active: !activeNotebookId && !activeTagId }"
        @click="selectAllNotes"
      >
        <el-icon><Collection /></el-icon>
        <span>全部笔记</span>
      </div>
    </div>

    <!-- 笔记本列表 -->
    <div class="sidebar-section">
      <div class="section-title">
        <span>笔记本</span>
        <el-button :icon="Plus" size="small" text @click="openAddNotebook" />
      </div>
      <div
        v-for="nb in notebookStore.notebooks"
        :key="nb.id"
        class="sidebar-item notebook-item"
        :class="{ active: activeNotebookId === nb.id }"
        @click="selectNotebook(nb.id)"
      >
        <el-icon><Collection /></el-icon>
        <span class="item-text">{{ nb.name }}</span>
        <span class="item-actions" @click.stop>
          <el-button :icon="Edit" size="small" text @click="openEditNotebook(nb)" />
          <el-button v-if="nb.id !== 1" :icon="Delete" size="small" text @click="handleDeleteNotebook(nb)" />
        </span>
      </div>
    </div>

    <!-- 标签列表 -->
    <div class="sidebar-section">
      <div class="section-title">
        <span>标签</span>
        <el-button :icon="Plus" size="small" text @click="openAddTag" />
      </div>
      <div
        v-for="tag in tags"
        :key="tag.id"
        class="sidebar-item tag-item"
        :class="{ active: activeTagId === tag.id }"
        @click="selectTag(tag.id)"
      >
        <span class="tag-dot" :style="{ background: tag.color }"></span>
        <span class="item-text">{{ tag.name }}</span>
        <span class="item-actions" @click.stop>
          <el-button :icon="Edit" size="small" text @click="openEditTag(tag)" />
          <el-button :icon="Delete" size="small" text @click="handleDeleteTag(tag)" />
        </span>
      </div>
    </div>

    <!-- 回收站 -->
    <div class="sidebar-bottom">
      <div
        class="sidebar-item trash-entry"
        :class="{ active: $route.path === '/trash' }"
        @click="router.push('/trash')"
      >
        <el-icon><DeleteFilled /></el-icon>
        <span>回收站</span>
      </div>
    </div>

    <!-- 新建笔记本弹窗 -->
    <el-dialog v-model="notebookDialogVisible" :title="isEditNotebook ? '编辑笔记本' : '新建笔记本'" width="420px">
      <el-form :model="notebookForm" label-position="top">
        <el-form-item label="名称">
          <el-input v-model="notebookForm.name" placeholder="输入笔记本名称" maxlength="100" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="notebookForm.description" type="textarea" :rows="3" placeholder="输入描述（可选）" maxlength="255" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="notebookDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleNotebookSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 新建标签弹窗 -->
    <el-dialog v-model="tagDialogVisible" :title="isEditTag ? '编辑标签' : '新建标签'" width="420px">
      <el-form :model="tagForm" label-position="top">
        <el-form-item label="名称">
          <el-input v-model="tagForm.name" placeholder="输入标签名称" maxlength="50" />
        </el-form-item>
        <el-form-item label="颜色">
          <div class="color-picker">
            <span
              v-for="c in colorOptions"
              :key="c"
              class="color-dot"
              :class="{ selected: tagForm.color === c }"
              :style="{ background: c }"
              @click="tagForm.color = c"
            ></span>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="tagDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleTagSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.sidebar {
  width: 240px;
  height: 100%;
  background: #fff;
  border-right: 1px solid #e4e7ed;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.sidebar-header {
  padding: 16px 16px 8px;
  border-bottom: 1px solid #ebeef5;
}

.sidebar-header h3 {
  font-size: 16px;
  color: #303133;
}

.sidebar-section {
  padding: 8px 0;
  border-bottom: 1px solid #ebeef5;
}

.section-title {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 4px 16px;
  font-size: 12px;
  color: #909399;
  font-weight: 500;
}

.sidebar-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 16px;
  cursor: pointer;
  font-size: 14px;
  color: #606266;
  transition: all 0.2s;
  border-radius: 4px;
  margin: 0 8px;
}

.sidebar-item:hover {
  background: #f0f2f5;
}

.sidebar-item.active {
  background: #ecf5ff;
  color: #409eff;
}

.item-text {
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.item-actions {
  display: none;
  gap: 2px;
}

.sidebar-item:hover .item-actions {
  display: flex;
}

.tag-dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
  flex-shrink: 0;
}

.sidebar-bottom {
  margin-top: auto;
  padding: 8px 0;
  border-top: 1px solid #ebeef5;
}

.color-picker {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.color-dot {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  cursor: pointer;
  border: 2px solid transparent;
  transition: all 0.2s;
}

.color-dot.selected {
  border-color: #303133;
  transform: scale(1.15);
}

.color-dot:hover {
  transform: scale(1.1);
}
</style>
