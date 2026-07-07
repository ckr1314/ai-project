import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getNotebookList, createNotebook, updateNotebook, deleteNotebook } from '../api/notebook'
import { ElMessage } from 'element-plus'

export const useNotebookStore = defineStore('notebook', () => {
  const notebooks = ref([])
  const loading = ref(false)

  async function fetchNotebooks() {
    loading.value = true
    try {
      const res = await getNotebookList()
      notebooks.value = res.data
    } finally {
      loading.value = false
    }
  }

  async function addNotebook(data) {
    await createNotebook(data)
    ElMessage.success('笔记本创建成功')
    await fetchNotebooks()
  }

  async function editNotebook(data) {
    await updateNotebook(data)
    ElMessage.success('笔记本更新成功')
    await fetchNotebooks()
  }

  async function removeNotebook(id) {
    await deleteNotebook(id)
    ElMessage.success('笔记本已删除')
    await fetchNotebooks()
  }

  return { notebooks, loading, fetchNotebooks, addNotebook, editNotebook, removeNotebook }
})
