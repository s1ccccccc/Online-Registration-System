export function formatDate(date: string) {
  return new Intl.DateTimeFormat('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    weekday: 'short'
  }).format(new Date(`${date}T00:00:00`));
}

export function maskIdCard(idCardNo: string) {
  if (idCardNo.length < 8) return idCardNo;
  return `${idCardNo.slice(0, 4)}**********${idCardNo.slice(-4)}`;
}

export function showError(error: unknown) {
  return error instanceof Error ? error.message : '操作失败，请稍后重试';
}
