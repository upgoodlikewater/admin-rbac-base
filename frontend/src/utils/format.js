/**
 * 把后端返回的 LocalDateTime（ISO 字符串）显示成 yyyy-MM-dd HH:mm:ss
 */
export function formatTime(value) {
  if (!value) {
    return '-'
  }
  return String(value).replace('T', ' ').slice(0, 19)
}
