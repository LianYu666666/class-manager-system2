<template>
  <div class="home-container">
    <el-header class="header">
      <div class="logo">
        <h1>在线课程平台</h1>
        <p>学习改变未来</p>
      </div>
      <el-button type="primary" @click="$router.push('/admin')">管理后台</el-button>
    </el-header>

    <div class="banner">
      <div class="banner-content">
        <h2>发现精彩课程</h2>
        <p>海量优质课程，助您成长</p>
      </div>
    </div>

    <el-main class="main">
      <section v-if="recommendedCourses.length > 0" class="recommended-section">
        <h2 class="section-title">
          <span class="icon">★</span>
          推荐课程
        </h2>
        <div class="course-list">
          <el-card
            v-for="course in recommendedCourses"
            :key="course.id"
            class="course-card"
            hover
          >
            <div class="course-cover">
              <img :src="course.coverImage || defaultCover" :alt="course.name" />
              <div v-if="course.isRecommended" class="recommend-badge">推荐</div>
            </div>
            <div class="course-info">
              <h3 class="course-name">{{ course.name }}</h3>
              <p class="course-desc">{{ course.description }}</p>
              <div class="course-meta">
                <span class="teacher">讲师: {{ course.teacher }}</span>
                <span class="duration">{{ course.duration }}分钟</span>
              </div>
              <div class="course-price">
                {{ course.price ? '¥' + course.price : '免费' }}
              </div>
            </div>
          </el-card>
        </div>
      </section>

      <section class="all-courses-section">
        <div class="section-header">
          <h2 class="section-title">全部课程</h2>
          <el-input
            v-model="searchKeyword"
            placeholder="搜索课程"
            class="search-input"
            @keyup.enter="searchCourses"
          >
            <template #append>
              <el-button @click="searchCourses">搜索</el-button>
            </template>
          </el-input>
        </div>
        <div class="course-list">
          <el-card
            v-for="course in courses"
            :key="course.id"
            class="course-card"
            hover
          >
            <div class="course-cover">
              <img :src="course.coverImage || defaultCover" :alt="course.name" />
              <div v-if="course.isRecommended" class="recommend-badge">推荐</div>
            </div>
            <div class="course-info">
              <h3 class="course-name">{{ course.name }}</h3>
              <p class="course-desc">{{ course.description }}</p>
              <div class="course-meta">
                <span class="teacher">讲师: {{ course.teacher }}</span>
                <span class="duration">{{ course.duration }}分钟</span>
              </div>
              <div class="course-price">
                {{ course.price ? '¥' + course.price : '免费' }}
              </div>
            </div>
          </el-card>
        </div>

        <div v-if="courses.length === 0" class="empty-state">
          <el-empty description="暂无课程" />
        </div>
      </section>
    </el-main>

    <el-footer class="footer">
      <p>© 2024 在线课程平台 - 学习改变未来</p>
    </el-footer>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'

const courses = ref([])
const recommendedCourses = ref([])
const searchKeyword = ref('')

const defaultCover = 'https://neeko-copilot.bytedance.net/api/text2image?prompt=online%20course%20learning%20education%20concept&image_size=landscape_16_9'

const fetchCourses = async () => {
  try {
    const response = await axios.get('/api/courses', {
      params: { keyword: searchKeyword.value }
    })
    courses.value = response.data
  } catch (error) {
    console.error('获取课程列表失败:', error)
  }
}

const fetchRecommendedCourses = async () => {
  try {
    const response = await axios.get('/api/courses/recommended')
    recommendedCourses.value = response.data
  } catch (error) {
    console.error('获取推荐课程失败:', error)
  }
}

const searchCourses = () => {
  fetchCourses()
}

onMounted(() => {
  fetchCourses()
  fetchRecommendedCourses()
})
</script>

<style scoped>
.home-container {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 40px;
  background-color: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.logo h1 {
  font-size: 24px;
  color: #409EFF;
  margin: 0;
}

.logo p {
  font-size: 12px;
  color: #999;
  margin: 4px 0 0 0;
}

.banner {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 60px 0;
  text-align: center;
  color: white;
}

.banner-content h2 {
  font-size: 36px;
  margin: 0 0 10px 0;
}

.banner-content p {
  font-size: 18px;
  margin: 0;
  opacity: 0.9;
}

.main {
  padding: 40px;
  flex: 1;
}

.section-title {
  font-size: 24px;
  margin: 0 0 20px 0;
  display: flex;
  align-items: center;
  gap: 8px;
}

.section-title .icon {
  color: #FFD700;
  font-size: 20px;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.search-input {
  width: 250px;
}

.course-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 24px;
}

.course-card {
  border-radius: 8px;
  overflow: hidden;
  transition: transform 0.2s;
}

.course-card:hover {
  transform: translateY(-4px);
}

.course-cover {
  position: relative;
  height: 180px;
  overflow: hidden;
}

.course-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.recommend-badge {
  position: absolute;
  top: 10px;
  right: 10px;
  background-color: #FF6B6B;
  color: white;
  padding: 4px 12px;
  border-radius: 4px;
  font-size: 12px;
}

.course-info {
  padding: 16px;
}

.course-name {
  font-size: 18px;
  font-weight: bold;
  margin: 0 0 8px 0;
  color: #333;
}

.course-desc {
  font-size: 14px;
  color: #666;
  margin: 0 0 12px 0;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.course-meta {
  display: flex;
  gap: 16px;
  font-size: 13px;
  color: #999;
  margin-bottom: 12px;
}

.course-price {
  font-size: 20px;
  font-weight: bold;
  color: #FF6B6B;
}

.empty-state {
  text-align: center;
  padding: 60px 0;
}

.footer {
  background-color: #f5f5f5;
  padding: 20px;
  text-align: center;
  color: #666;
  font-size: 14px;
}
</style>