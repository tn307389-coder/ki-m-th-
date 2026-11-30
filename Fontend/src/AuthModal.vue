<script setup>
import { ref } from 'vue'
import { X } from 'lucide-vue-next'
import { saveSession } from './auth.js'

const props = defineProps({ initialMode: { type: String, default: 'login' } })
const emit = defineEmits(['close', 'authenticated'])
const API = import.meta.env.VITE_API_URL || '/api'

const mode = ref(props.initialMode === 'register' ? 'register' : 'login')
const username = ref('')
const password = ref('')
const confirm = ref('')
const error = ref('')
const busy = ref(false)

function switchMode(next) {
  mode.value = next
  error.value = ''
}

async function submit() {
  error.value = ''
  if (mode.value === 'register' && password.value !== confirm.value) {
    error.value = 'Mật khẩu nhập lại không khớp'
    return
  }
  busy.value = true
  try {
    const r = await fetch(`${API}/auth/${mode.value}`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ username: username.value, password: password.value }),
    })
    const data = await r.json().catch(() => ({}))
    if (!r.ok) throw Error(data.message || 'Không thể xác thực. Vui lòng thử lại.')
    saveSession(data)
    emit('authenticated', data)
  } catch (e) {
    error.value = e.message
  } finally {
    busy.value = false
  }
}
</script>

<template>
  <div class="auth-backdrop" @click.self="emit('close')">
    <section class="auth-modal">
      <button class="auth-close" type="button" @click="emit('close')"><X :size="18" /></button>
      <div class="auth-eyebrow">PAWCAFÉ MEMBER</div>
      <h2>{{ mode === 'login' ? 'Đăng nhập' : 'Đăng ký' }}</h2>
      <p class="auth-sub">{{ mode === 'login' ? 'Chào mừng bạn quay lại quán nhỏ.' : 'Tạo tài khoản để quản lý quán.' }}</p>
      <div class="auth-tabs">
        <button id="auth-tab-login" type="button" :class="{ active: mode === 'login' }" @click="switchMode('login')">Đăng nhập</button>
        <button id="auth-tab-register" type="button" :class="{ active: mode === 'register' }" @click="switchMode('register')">Đăng ký</button>
      </div>
      <form @submit.prevent="submit">
        <label>Tên đăng nhập
          <input id="auth-username" v-model="username" autocomplete="username" required placeholder="vd: sinhvien01" />
        </label>
        <label>Mật khẩu
          <input id="auth-password" v-model="password" type="password" autocomplete="current-password" required placeholder="Tối thiểu 6 ký tự" />
        </label>
        <label v-if="mode === 'register'">Nhập lại mật khẩu
          <input id="auth-confirm" v-model="confirm" type="password" autocomplete="new-password" required placeholder="Nhập lại mật khẩu" />
        </label>
        <p v-if="error" class="auth-error">{{ error }}</p>
        <button id="auth-submit" class="btn btn-dark auth-submit" type="submit" :disabled="busy">
          {{ busy ? 'Đang xử lý…' : (mode === 'login' ? 'Đăng nhập' : 'Tạo tài khoản') }}
        </button>
      </form>
    </section>
  </div>
</template>

<style scoped>
.auth-backdrop{position:fixed;inset:0;background:#1d241d99;display:grid;place-items:center;z-index:120;padding:20px}
.auth-modal{position:relative;background:#fffdf8;width:min(420px,100%);border-radius:6px;padding:34px 30px 28px;box-shadow:0 30px 80px #0003}
.auth-close{position:absolute;top:14px;right:14px;border:0;background:none;color:#6b7266;cursor:pointer}
.auth-eyebrow{font-size:9px;letter-spacing:2px;color:#889180;font-weight:700}
.auth-modal h2{font-size:27px;margin:8px 0 4px;color:#2f342e}
.auth-sub{font-size:12px;color:#7c8377;margin:0 0 18px}
.auth-tabs{display:flex;gap:6px;background:#f0eee7;border-radius:4px;padding:4px;margin-bottom:16px}
.auth-tabs button{flex:1;border:0;background:none;padding:8px;font-size:12px;color:#6b7266;border-radius:3px;cursor:pointer}
.auth-tabs button.active{background:#fff;color:#2f342e;box-shadow:0 1px 3px #0001;font-weight:600}
.auth-modal label{display:block;font-size:11px;color:#5c6358;margin-bottom:12px}
.auth-modal input{display:block;width:100%;margin-top:6px;padding:10px 12px;border:1px solid #ddd9cf;border-radius:3px;font-size:13px;background:#fff}
.auth-error{color:#b23b2e;font-size:12px;margin:0 0 12px}
.auth-submit{width:100%;justify-content:center}
</style>
