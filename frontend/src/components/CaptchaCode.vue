<template>
  <img
    :src="captchaImage"
    :width="width"
    :height="height"
    class="captcha-image"
    @click="refreshCaptcha"
    alt="验证码"
  />
</template>

<script setup>
import { ref, onMounted, defineExpose } from 'vue'
import request from '@/utils/request'

const props = defineProps({
  width: {
    type: Number,
    default: 120
  },
  height: {
    type: Number,
    default: 40
  }
})

const emit = defineEmits(['update:captchaId'])

const captchaImage = ref('')
const captchaId = ref('')

// 从后端获取验证码
const refreshCaptcha = async () => {
  try {
    const res = await request.get('/auth/captcha')
    captchaId.value = res.data.captchaId
    captchaImage.value = res.data.captchaImage
    emit('update:captchaId', captchaId.value)
  } catch (e) {
    console.error('获取验证码失败:', e)
  }
}

onMounted(() => {
  refreshCaptcha()
})

defineExpose({
  refreshCaptcha
})
</script>

<style scoped>
.captcha-image {
  cursor: pointer;
  border-radius: 4px;
  vertical-align: middle;
}
</style>
