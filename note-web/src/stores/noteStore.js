import { defineStore } from 'pinia'
import { ref } from 'vue'
import {
  getNoteList, getNotesByTag, getNoteDetail,
  createNote, updateNote, deleteNote, togglePin,
  getTrashList, restoreNote, forceDeleteNote, clearTrash
} from '../api/note'
import { ElMessage } from 'element-plus'

export const useNoteStore = defineStore('note', () => {
  const notes = ref([])
  const currentNote = ref(null)
  const total = ref(0)
  const loading = ref(false)
  const currentPage = ref(1)
  const pageSize = ref(20)

  // 筛选条件
  const filterNotebookId = ref(null)
  const filterTagId = ref(null)
  const filterKeyword = ref('')

  async function fetchNotes(pageNum = 1) {
    loading.value = true
    currentPage.value = pageNum
    try {
      let res
      if (filterTagId.value) {
        res = await getNotesByTag({
          pageNum, pageSize: pageSize.value,
          tagId: filterTagId.value,
          keyword: filterKeyword.value || undefined
        })
      } else {
        res = await getNoteList({
          pageNum, pageSize: pageSize.value,
          notebookId: filterNotebookId.value || undefined,
          keyword: filterKeyword.value || undefined
        })
      }
      notes.value = res.data.records || []
      total.value = res.data.total || 0
    } finally {
      loading.value = false
    }
  }

  async function fetchNoteDetail(id) {
    loading.value = true
    try {
      const res = await getNoteDetail(id)
      currentNote.value = res.data
      return res.data
    } finally {
      loading.value = false
    }
  }

  async function addNote(data) {
    await createNote(data)
    ElMessage.success('笔记创建成功')
    await fetchNotes(currentPage.value)
  }

  async function editNote(data) {
    await updateNote(data)
    ElMessage.success('笔记保存成功')
    currentNote.value = null
    await fetchNotes(currentPage.value)
  }

  async function removeNote(id) {
    await deleteNote(id)
    ElMessage.success('笔记已移入回收站')
    currentNote.value = null
    await fetchNotes(currentPage.value)
  }

  async function pinNote(id) {
    await togglePin(id)
    await fetchNotes(currentPage.value)
  }

  async function restoreNoteById(id) {
    await restoreNote(id)
    ElMessage.success('笔记已恢复')
  }

  async function forceDelete(id) {
    await forceDeleteNote(id)
    ElMessage.success('笔记已彻底删除')
  }

  async function emptyTrash() {
    await clearTrash()
    ElMessage.success('回收站已清空')
  }

  function setFilter({ notebookId, tagId, keyword }) {
    if (notebookId !== undefined) filterNotebookId.value = notebookId
    if (tagId !== undefined) filterTagId.value = tagId
    if (keyword !== undefined) filterKeyword.value = keyword
    fetchNotes(1)
  }

  function clearFilter() {
    filterNotebookId.value = null
    filterTagId.value = null
    filterKeyword.value = ''
  }

  return {
    notes, currentNote, total, loading, currentPage, pageSize,
    filterNotebookId, filterTagId, filterKeyword,
    fetchNotes, fetchNoteDetail, addNote, editNote,
    removeNote, pinNote, restoreNoteById, forceDelete, emptyTrash,
    setFilter, clearFilter
  }
})
