<template>
  <div class="admin-container">
    <el-header class="header">
      <h1>课程管理后台</h1>
      <el-button type="primary" @click="showAddModal = true">添加课程</el-button>
    </el-header>

    <el-main class="main">
      <el-input
        v-model="searchKeyword"
        placeholder="搜索课程名称"
        class="search-input"
        @keyup.enter="searchCourses"
      >
        <template #append>
          <el-button @click="searchCourses">搜索</el-button>
        </template>
      </el-input>

      <el-table :data="courses" border style="width: 100%">
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="name" label="课程名称" />
        <el-table-column prop="teacher" label="讲师" width="100" />
        <el-table-column prop="duration" label="时长(分钟)" width="120" />
        <el-table-column prop="price" label="价格" width="100">
          <template #default="scope">
            {{ scope.row.price ? '¥' + scope.row.price : '免费' }}
          </template>
        </el-table-column>
        <el-table-column prop="isRecommended" label="推荐" width="80">
          <template #default="scope">
            <el-tag :type="scope.row.isRecommended ? 'success' : 'info'">
              {{ scope.row.isRecommended ? '是' : '否' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="180">
          <template #default="scope">
            {{ formatDate(scope.row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180">
          <template #default="scope">
            <el-button size="small" @click="editCourse(scope.row)">编辑</el-button>
            <el-button size="small" type="danger" @click="deleteCourse(scope.row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        :current-page="currentPage"
        :page-sizes="[10, 20, 50]"
        :page-size="pageSize"
        layout="total, sizes, prev, pager, next, jumper"
        :total="total"
      >
      </el-pagination>
    </el-main>

    <el-dialog :title="editForm.id ? '编辑课程' : '添加课程'" :visible.sync="showAddModal" width="500px">
      <el-form :model="editForm" label-width="100px" :rules="rules" ref="formRef">
        <el-form-item label="课程名称" prop="name">
          <el-input v-model="editForm.name" />
        </el-form-item>
        <el-form-item label="课程描述" prop="description">
          <el-textarea v-model="editForm.description" :rows="3" />
        </el-form-item>
        <el-form-item label="讲师" prop="teacher">
          <el-input v-model="editForm.teacher" />
        </el-form-item>
        <el-form-item label="时长(分钟)" prop="duration">
          <el-input v-model.number="editForm.duration" type="number" />
        </el-form-item>
        <el-form-item label="价格" prop="price">
          <el-input v-model.number="editForm.price" type="number" placeholder="免费请留空" />
        </el-form-item>
        <el-form-item label="封面图片" prop="coverImage">
          <el-input v-model="editForm.coverImage" placeholder="图片URL" />
        </el-form-item>
        <el-form-item label="推荐课程">
          <el-switch v-model="editForm.isRecommended" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddModal = false">取消</el-button>
        <el-button type="primary" @click="saveCourse">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'

const courses = ref([])
const searchKeyword = ref('')
const showAddModal = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const editForm = ref({
  id: null,
  name: '',
  description: '',
  teacher: '',
  duration: 0,
  price: null,
  coverImage: '',
  isRecommended: false
})

const rules = {
  name: [
    { required: true, message: '请输入课程名称', trigger: 'blur' }
  ],
  duration: [
    { required: true, message: '请输入课程时长', trigger: 'blur' },
    { type: 'number', min: 1, message: '时长必须大于0', trigger: 'blur' }
  ]
}

const formRef = ref(null)

const fetchCourses = async () => {
  try {
    const response = await axios.get('/api/courses', {
      params: { keyword: searchKeyword.value }
    })
    courses.value = response.data
    total.value = response.data.length
  } catch (error) {
    console.error('获取课程列表失败:', error)
  }
}

const searchCourses = () => {
  currentPage.value = 1
  fetchCourses()
}

const handleSizeChange = (val) => {
  pageSize.value = val
}

const handleCurrentChange = (val) => {
  currentPage.value = val
}

const editCourse = (course) => {
  editForm.value = { ...course }
  showAddModal.value = true
}

const saveCourse = async () => {
  if (!formRef.value) return
  formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        if (editForm.value.id) {
          await axios.put(`/api/courses/${editForm.value.id}`, editForm.value)
        } else {
          await axios.post('/api/courses', editForm.value)
        }
        showAddModal.value = false
        fetchCourses()
        editForm.value = {
          id: null,
          name: '',
          description: '',
          teacher: '',
          duration: 0,
          price: null,
          coverImage: '',
          isRecommended: false
        }
      } catch (error) {
        console.error('保存课程失败:', error)
      }
    }
  })
}

const deleteCourse = async (id) => {
  try {
    await axios.delete(`/api/courses/${id}`)
    fetchCourses()
  } catch (error) {
    console.error('删除课程失败:', error)
  }
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN')
}

onMounted(() => {
  fetchCourses()
})
</script>

<style scoped>
.admin-container {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 20px;
  background-color: #409EFF;
  color: white;
}

.header h1 {
  font-size: 20px;
  font-weight: normal;
}

.main {
  padding: 20px;
}

.search-input {
  width: 300px;
  margin-bottom: 20px;
}
</style>