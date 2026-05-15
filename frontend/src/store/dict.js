import { defineStore } from 'pinia'
import { ref } from 'vue'
import { listDictTypes, listDictData, getDeptTree, listRoles } from '@/api/system'

/**
 * 共享数据store：字典、科室、角色
 * 所有模块通过此store获取下拉选项数据，确保数据一致性
 */
export const useDictStore = defineStore('dict', () => {
  // 字典类型列表
  const dictTypes = ref([])
  // 字典数据缓存 { dictTypeCode: [dictDataList] }
  const dictDataMap = ref({})
  // 科室列表（扁平化）
  const deptList = ref([])
  // 科室树
  const deptTree = ref([])
  // 角色列表
  const roleList = ref([])
  // 加载状态
  const loaded = ref({ dept: false, role: false, dictType: false })

  /** 扁平化科室树（排除顶级医院节点，只保留下级科室） */
  const flattenDeptTree = (tree, result = []) => {
    for (const node of tree) {
      if (node.type !== 'hospital') {
        result.push({ id: node.id, name: node.name, code: node.code, type: node.type })
      }
      if (node.children?.length) {
        flattenDeptTree(node.children, result)
      }
    }
    return result
  }

  /** 加载科室数据 */
  const loadDeptList = async (force = false) => {
    if (loaded.value.dept && !force) return deptList.value
    try {
      const res = await getDeptTree()
      deptTree.value = res.data || []
      deptList.value = flattenDeptTree(deptTree.value)
      loaded.value.dept = true
    } catch (e) { console.error('加载科室数据失败:', e) }
    return deptList.value
  }

  /** 加载角色列表 */
  const loadRoleList = async (force = false) => {
    if (loaded.value.role && !force) return roleList.value
    try {
      const res = await listRoles()
      roleList.value = (res.data || []).map(r => ({ id: r.id, name: r.name, code: r.code, status: r.status }))
      loaded.value.role = true
    } catch (e) { console.error('加载角色数据失败:', e) }
    return roleList.value
  }

  /** 加载字典类型 */
  const loadDictTypes = async (force = false) => {
    if (loaded.value.dictType && !force) return dictTypes.value
    try {
      const res = await listDictTypes()
      dictTypes.value = res.data || []
      loaded.value.dictType = true
    } catch (e) { console.error('加载字典类型失败:', e) }
    return dictTypes.value
  }

  /** 根据字典类型ID获取字典数据 */
  const loadDictData = async (dictTypeId, force = false) => {
    const key = String(dictTypeId)
    if (dictDataMap.value[key] && !force) return dictDataMap.value[key]
    try {
      const res = await listDictData(dictTypeId)
      dictDataMap.value[key] = res.data || []
    } catch (e) { console.error('加载字典数据失败:', e) }
    return dictDataMap.value[key] || []
  }

  /**
   * 根据字典类型code获取字典数据（只返回启用状态的数据）
   * 先从dictTypes中找到对应的typeId，再加载数据
   */
  const getDictDataByCode = async (typeCode, force = false) => {
    await loadDictTypes(force)
    const type = dictTypes.value.find(t => t.code === typeCode)
    if (!type) return []
    const allData = await loadDictData(type.id, force)
    return allData.filter(item => item.status === 1)
  }

  /** 刷新所有缓存 */
  const refreshAll = () => {
    loaded.value = { dept: false, role: false, dictType: false }
    dictDataMap.value = {}
  }

  return {
    deptList, deptTree, roleList, dictTypes, dictDataMap,
    loadDeptList, loadRoleList, loadDictTypes, loadDictData, getDictDataByCode,
    refreshAll
  }
})
