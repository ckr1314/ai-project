<script setup>
import { ref, watch, onMounted, onBeforeUnmount, nextTick } from 'vue'
import { getNotebookList } from '../api/notebook'
import { getTagList } from '../api/tag'
import Quill from 'quill'
import 'quill/dist/quill.snow.css'
import { ElMessage } from 'element-plus'

const props = defineProps({
  visible: Boolean,
  note: Object // null 表示新建
})

const emit = defineEmits(['close', 'save'])

const title = ref('')
const notebookId = ref(null)
const selectedTags = ref([])
const notebooks = ref([])
const tags = ref([])
const saving = ref(false)

const editorRef = ref(null)
let quill = null

// Quill 工具栏配置
const toolbarOptions = [
  ['bold', 'italic', 'underline', 'strike'],
  [{ header: [1, 2, 3, false] }],
  [{ color: [] }, { background: [] }],
  [{ list: 'ordered' }, { list: 'bullet' }],
  [{ align: [] }],
  ['blockquote', 'code-block'],
  ['link', 'image'],
  ['clean']
]

watch(() => props.visible, (val) => {
  if (val) {
    nextTick(() => initEditor())
  }
})

watch(() => props.note, (note) => {
  if (note) {
    title.value = note.title || ''
    notebookId.value = note.notebookId
    selectedTags.value = note.tags ? note.tags.map(t => t.id) : []
    if (quill && note.content) {
      quill.root.innerHTML = note.content
    }
  } else {
    title.value = ''
    notebookId.value = null
    selectedTags.value = []
    if (quill) {
      quill.root.innerHTML = ''
    }
  }
})

async function fetchMeta() {
  const [nbRes, tagRes] = await Promise.all([
    getNotebookList(),
    getTagList()
  ])
  notebooks.value = nbRes.data
  tags.value = tagRes.data
}

function initEditor() {
  if (quill) {
    quill.root.innerHTML = props.note?.content || ''
    return
  }
  quill = new Quill(editorRef.value, {
    theme: 'snow',
    modules: {
      toolbar: toolbarOptions
    },
    placeholder: '开始记录...'
  })

  if (props.note?.content) {
    quill.root.innerHTML = props.note.content
  }
}

onMounted(() => {
  fetchMeta()
})

onBeforeUnmount(() => {
  if (quill) {
    quill = null
  }
})

async function handleSave() {
  if (!title.value.trim()) {
    ElMessage.warning('请输入笔记标题')
    return
  }
  saving.value = true
  try {
    const content = quill ? quill.root.innerHTML : ''
    const data = {
      id: props.note?.id,
      title: title.value.trim(),
      content,
      notebookId: notebookId.value,
      tagIds: selectedTags.value
    }
    emit('save', data)
  } finally {
    saving.value = false
  }
}

function handleClose() {
  emit('close')
}
</script>

<template>
  <el-dialog
    :model-value="visible"
    @update:model-value="emit('close')"
    :title="note ? '编辑笔记' : '新建笔记'"
    width="800px"
    :close-on-click-modal="false"
    destroy-on-close
  >
    <div class="editor-form">
      <!-- 标题 -->
      <div class="field-row">
        <el-input
          v-model="title"
          placeholder="笔记标题"
          size="large"
          class="title-input"
          maxlength="200"
        />
      </div>

      <!-- 元数据行 -->
      <div class="field-row meta-row">
        <el-select v-model="notebookId" placeholder="选择笔记本" clearable style="width: 180px">
          <el-option
            v-for="nb in notebooks"
            :key="nb.id"
            :label="nb.name"
            :value="nb.id"
          />
        </el-select>

        <el-select
          v-model="selectedTags"
          multiple
          placeholder="选择标签"
          style="width: 280px"
        >
          <el-option
            v-for="tag in tags"
            :key="tag.id"
            :label="tag.name"
            :value="tag.id"
          >
            <span class="tag-option">
              <span class="tag-color-dot" :style="{ background: tag.color }"></span>
              {{ tag.name }}
            </span>
          </el-option>
        </el-select>
      </div>

      <!-- 富文本编辑器 -->
      <div class="editor-wrapper">
        <div ref="editorRef" class="quill-editor"></div>
      </div>
    </div>

    <template #footer>
      <el-button @click="handleClose">取消</el-button>
      <el-button type="primary" @click="handleSave" :loading="saving">
        {{ note ? '保存修改' : '创建笔记' }}
      </el-button>
    </template>
  </el-dialog>
</template>

<style scoped>
.editor-form {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.title-input :deep(.el-input__inner) {
  font-size: 18px;
  font-weight: 600;
  border: none;
  padding-left: 0;
}

.title-input :deep(.el-input__wrapper) {
  box-shadow: none !important;
}

.meta-row {
  display: flex;
  gap: 12px;
}

.editor-wrapper {
  border: 1px solid #dcdfe6;
  border-radius: 6px;
  overflow: hidden;
}

.quill-editor {
  min-height: 300px;
}

.quill-editor :deep(.ql-editor) {
  min-height: 300px;
  font-size: 15px;
  line-height: 1.8;
}

.quill-editor :deep(.ql-toolbar) {
  border: none;
  border-bottom: 1px solid #ebeef5;
}

.quill-editor :deep(.ql-container) {
  border: none;
}

.tag-option {
  display: flex;
  align-items: center;
  gap: 6px;
}

.tag-color-dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
}
</style>
