/**
 * 跳转到登录页，自动拼接 Vite BASE_URL 前缀（如 /web/）
 * 用于非 Vue 组件上下文中（axios 拦截器、SSE 客户端等），
 * 因为 raw window.location.href = '/#/login' 会丢失 base 路径。
 */
export function redirectToLogin(): void {
  const base = import.meta.env.BASE_URL || '/'
  window.location.href = `${base}#/login`
}
