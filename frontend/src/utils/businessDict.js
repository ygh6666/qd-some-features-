export const DEFAULT_PROJECT_TYPE_OPTIONS = [
  { label: '重点项目', value: 'key' },
  { label: '一般项目', value: 'normal' }
]

export const DEFAULT_PROJECT_LEVEL_OPTIONS = [
  { label: '国家级', value: 'national' },
  { label: '省级', value: 'provincial' },
  { label: '市级', value: 'municipal' },
  { label: '院级', value: 'hospital' }
]

export const DEFAULT_EXPENSE_CATEGORY_OPTIONS = [
  { label: '设备费', value: 'equipment' },
  { label: '材料费', value: 'material' },
  { label: '测试化验加工费', value: 'test' },
  { label: '燃料动力费', value: 'fuel' },
  { label: '差旅费', value: 'travel' },
  { label: '会议费', value: 'conference' },
  { label: '国际合作与交流费', value: 'cooperation' },
  { label: '出版/文献/信息传播费', value: 'publication' },
  { label: '劳务费', value: 'labor' },
  { label: '专家咨询费', value: 'expert' },
  { label: '间接费用', value: 'indirect' },
  { label: '其他支出', value: 'other' }
]

export const DEFAULT_FUND_SOURCE_OPTIONS = [
  { label: '国家自然科学基金', value: 'nsfc' },
  { label: '省部级科研基金', value: 'provincial' },
  { label: '市级科研基金', value: 'municipal' },
  { label: '医院自筹', value: 'hospital' },
  { label: '横向合作', value: 'horizontal' },
  { label: '其他', value: 'other' }
]

const cloneOptions = (options = []) => options.map(item => ({ ...item }))

const normalizeText = (value) => String(value ?? '').trim()

const ensureOptionListInternal = (options, fallbackOptions, normalizer) => {
  const source = Array.isArray(options) && options.length ? options : fallbackOptions
  const fallbackLabelMap = new Map(
    fallbackOptions.map(item => [normalizer ? normalizer(item.value) : normalizeText(item.value), item.label])
  )
  const result = []
  const seen = new Set()

  source.forEach((item) => {
    const rawValue = normalizer ? normalizer(item?.value) : normalizeText(item?.value)
    if (!rawValue || seen.has(rawValue)) {
      return
    }
    const label = normalizeText(item?.label) || fallbackLabelMap.get(rawValue) || rawValue
    result.push({ label, value: rawValue })
    seen.add(rawValue)
  })

  return result.length ? result : cloneOptions(fallbackOptions)
}

export const ensureOptionList = (options, fallbackOptions) => (
  ensureOptionListInternal(options, fallbackOptions, null)
)

const EXPENSE_CATEGORY_ALIASES = {
  equipment: 'equipment',
  '设备费': 'equipment',
  material: 'material',
  materials: 'material',
  '材料费': 'material',
  test: 'test',
  testing: 'test',
  '测试化验费': 'test',
  '测试化验加工费': 'test',
  fuel: 'fuel',
  '燃料动力费': 'fuel',
  travel: 'travel',
  '差旅费': 'travel',
  conference: 'conference',
  '会议费': 'conference',
  cooperation: 'cooperation',
  '国际合作与交流费': 'cooperation',
  publication: 'publication',
  '出版/文献费': 'publication',
  '出版/文献/信息传播费': 'publication',
  '出版/文献/信息传播/知识产权事务费': 'publication',
  labor: 'labor',
  '劳务费': 'labor',
  expert: 'expert',
  consultation: 'expert',
  '专家咨询费': 'expert',
  indirect: 'indirect',
  '间接费用': 'indirect',
  other: 'other',
  '其他': 'other',
  '其他支出': 'other'
}

const FUND_SOURCE_ALIASES = {
  nsfc: 'nsfc',
  '国家自然科学基金': 'nsfc',
  provincial: 'provincial',
  '省部级科研基金': 'provincial',
  '省级科研基金': 'provincial',
  '省部级': 'provincial',
  municipal: 'municipal',
  '市级科研基金': 'municipal',
  '市级': 'municipal',
  hospital: 'hospital',
  '医院自筹': 'hospital',
  horizontal: 'horizontal',
  '横向合作': 'horizontal',
  other: 'other',
  '其他': 'other'
}

const normalizeAliasValue = (value, aliases, fallbackValue = '') => {
  const rawValue = normalizeText(value)
  if (!rawValue) {
    return fallbackValue
  }
  return aliases[rawValue] || aliases[rawValue.toLowerCase()] || rawValue
}

export const normalizeExpenseCategory = (value, fallbackValue = 'other') => (
  normalizeAliasValue(value, EXPENSE_CATEGORY_ALIASES, fallbackValue)
)

export const normalizeFundSource = (value, fallbackValue = '') => (
  normalizeAliasValue(value, FUND_SOURCE_ALIASES, fallbackValue)
)

export const normalizeExpenseCategoryOptions = (options) => (
  ensureOptionListInternal(options, DEFAULT_EXPENSE_CATEGORY_OPTIONS, value => normalizeExpenseCategory(value, 'other'))
)

export const normalizeFundSourceOptions = (options) => (
  ensureOptionListInternal(options, DEFAULT_FUND_SOURCE_OPTIONS, value => normalizeFundSource(value, 'other'))
)

const resolveOptionLabel = (value, options, normalizer, fallbackOptions) => {
  const normalizedValue = normalizer(value, '')
  if (!normalizedValue) {
    return normalizeText(value) || '-'
  }
  const normalizedOptions = ensureOptionListInternal(options, fallbackOptions, optionValue => normalizer(optionValue, ''))
  const match = normalizedOptions.find(item => item.value === normalizedValue)
  return match?.label || normalizeText(value) || normalizedValue
}

export const getExpenseCategoryLabel = (value, options = DEFAULT_EXPENSE_CATEGORY_OPTIONS) => (
  resolveOptionLabel(value, options, normalizeExpenseCategory, DEFAULT_EXPENSE_CATEGORY_OPTIONS)
)

export const getFundSourceLabel = (value, options = DEFAULT_FUND_SOURCE_OPTIONS) => (
  resolveOptionLabel(value, options, normalizeFundSource, DEFAULT_FUND_SOURCE_OPTIONS)
)
