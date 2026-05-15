const PROJECT_EXCLUDED_DEPARTMENT_NAMES = new Set([
  '财务部',
  '科研管理部',
  '伦理委员会'
])

const PROJECT_EXCLUDED_DEPARTMENT_CODES = new Set([
  'FINANCE_OFFICE',
  'RESEARCH_OFFICE',
  'ETHICS_COMMITTEE'
])

export const isProjectApplicantDepartment = (dept) => {
  if (!dept) {
    return false
  }

  const type = String(dept.type || '').trim().toLowerCase()
  const name = String(dept.name || '').trim()
  const code = String(dept.code || '').trim().toUpperCase()

  if (!name) {
    return false
  }
  if (type && type !== 'department') {
    return false
  }
  if (PROJECT_EXCLUDED_DEPARTMENT_NAMES.has(name)) {
    return false
  }
  if (code && PROJECT_EXCLUDED_DEPARTMENT_CODES.has(code)) {
    return false
  }
  return true
}

export const filterProjectApplicantDepartments = (departments = []) => (
  (Array.isArray(departments) ? departments : []).filter(isProjectApplicantDepartment)
)

