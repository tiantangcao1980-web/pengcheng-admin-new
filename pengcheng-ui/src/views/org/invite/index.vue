<template>
  <div class="page-container">
    <n-card class="page-layout">
      <div class="search-form">
        <n-form inline label-placement="left">
          <n-form-item label="邀请状态">
            <n-select
              v-model:value="statusFilter"
              :options="statusOptions"
              clearable
              placeholder="全部状态"
              style="width: 140px"
            />
          </n-form-item>
          <n-form-item>
            <n-space>
              <n-button type="primary" @click="loadInvites">
                <template #icon><n-icon><SearchOutline /></n-icon></template>
                查询
              </n-button>
              <n-button @click="handleReset">
                <template #icon><n-icon><RefreshOutline /></n-icon></template>
                重置
              </n-button>
            </n-space>
          </n-form-item>
        </n-form>
      </div>

      <div class="table-toolbar">
        <n-button v-if="canCreateInvite" type="primary" @click="handleOpenCreate">
          <template #icon><n-icon><AddOutline /></n-icon></template>
          新建邀请
        </n-button>
      </div>

      <n-data-table
        :columns="columns"
        :data="tableData"
        :loading="loading"
        :row-key="(row: OrgInvite) => row.id"
        :scroll-x="1180"
      />
    </n-card>

    <n-modal
      v-model:show="modalVisible"
      title="新建成员邀请"
      preset="card"
      style="width: 620px"
      :mask-closable="false"
    >
      <n-form ref="formRef" :model="formData" label-placement="left" label-width="90" class="modal-form">
        <n-form-item label="邀请邮箱">
          <n-input v-model:value="formData.email" clearable placeholder="请输入被邀请人的邮箱" />
        </n-form-item>
        <n-form-item label="邀请手机">
          <n-input v-model:value="formData.phone" clearable placeholder="请输入被邀请人的手机号" />
        </n-form-item>
        <n-form-item label="所属部门">
          <n-tree-select
            v-model:value="formData.deptId"
            :options="deptOptions"
            clearable
            default-expand-all
            placeholder="请选择成员加入后的部门"
          />
        </n-form-item>
        <n-form-item label="授权角色">
          <n-select
            v-model:value="formData.roleIds"
            :options="roleOptions"
            multiple
            clearable
            placeholder="请选择成员加入后的角色"
          />
        </n-form-item>
        <n-form-item label="有效期至">
          <n-date-picker
            v-model:value="formData.expiresAtTs"
            type="datetime"
            clearable
            style="width: 100%"
          />
        </n-form-item>
      </n-form>
      <template #footer>
        <n-space justify="end">
          <n-button @click="modalVisible = false">取消</n-button>
          <n-button type="primary" :loading="submitLoading" @click="handleCreate">创建邀请</n-button>
        </n-space>
      </template>
    </n-modal>
  </div>
</template>

<script setup lang="ts">
import { computed, h, onMounted, reactive, ref } from 'vue'
import {
  NButton,
  NIcon,
  NSpace,
  NTag,
  useDialog,
  useMessage,
  type DataTableColumns,
  type FormInst,
  type TreeSelectOption
} from 'naive-ui'
import { AddOutline, CopyOutline, LinkOutline, RefreshOutline, SearchOutline, TrashOutline } from '@vicons/ionicons5'
import { orgInviteApi, deptApi, type OrgInvite, type SysDept } from '@/api/org'
import { roleApi, type SysRole } from '@/api/system'
import { useUserStore } from '@/stores/user'

interface InviteForm {
  email: string
  phone: string
  deptId: number | null
  roleIds: number[]
  expiresAtTs: number | null
}

const DEFAULT_INVITE_DAYS = 7

const message = useMessage()
const dialog = useDialog()
const userStore = useUserStore()
const hasPermission = (permission: string) => userStore.hasPermission(permission)

const statusFilter = ref<number | null>(null)
const tableData = ref<OrgInvite[]>([])
const loading = ref(false)
const modalVisible = ref(false)
const submitLoading = ref(false)
const formRef = ref<FormInst | null>(null)

const roles = ref<SysRole[]>([])
const deptTree = ref<SysDept[]>([])

const formData = reactive<InviteForm>({
  email: '',
  phone: '',
  deptId: null,
  roleIds: [],
  expiresAtTs: defaultExpiresAt()
})

const statusOptions = [
  { label: '待接受', value: 0 },
  { label: '已接受', value: 1 },
  { label: '已撤销', value: 2 },
  { label: '已过期', value: 3 }
]

const canCreateInvite = computed(() => hasPermission('sys:dept:edit'))

const roleOptions = computed(() =>
  roles.value
    .filter(role => role.id)
    .map(role => ({
      label: `${role.name}${role.code ? `（${role.code}）` : ''}`,
      value: role.id as number,
      disabled: role.status !== 1
    }))
)

const roleNameMap = computed(() => {
  const map = new Map<number, string>()
  roles.value.forEach(role => {
    if (role.id) {
      map.set(role.id, role.name)
    }
  })
  return map
})

const deptNameMap = computed(() => {
  const map = new Map<number, string>()
  collectDeptNames(deptTree.value, map)
  return map
})

const deptOptions = computed<TreeSelectOption[]>(() => convertDeptOptions(deptTree.value))

const columns: DataTableColumns<OrgInvite> = [
  {
    title: '邀请码',
    key: 'inviteCode',
    width: 210,
    fixed: 'left',
    render(row) {
      return h(NSpace, { align: 'center', size: 4 }, {
        default: () => [
          h('span', { class: 'invite-code' }, row.inviteCode || '-'),
          h(NButton, {
            size: 'tiny',
            circle: true,
            tertiary: true,
            title: '复制邀请码',
            onClick: () => copyText(row.inviteCode, '邀请码已复制')
          }, { icon: () => h(NIcon, null, { default: () => h(CopyOutline) }) })
        ]
      })
    }
  },
  { title: '邮箱', key: 'email', width: 180, render: row => row.email || '-' },
  { title: '手机号', key: 'phone', width: 130, render: row => row.phone || '-' },
  {
    title: '部门',
    key: 'deptId',
    width: 150,
    render(row) {
      return row.deptId ? deptNameMap.value.get(row.deptId) || `#${row.deptId}` : '-'
    }
  },
  {
    title: '角色',
    key: 'roleIds',
    width: 220,
    render(row) {
      const roleIds = normalizeRoleIds(row)
      if (roleIds.length === 0) {
        return '-'
      }
      return h(NSpace, { size: 4 }, {
        default: () => roleIds.map(roleId => h(
          NTag,
          { size: 'small', type: 'info' },
          { default: () => roleNameMap.value.get(roleId) || `#${roleId}` }
        ))
      })
    }
  },
  {
    title: '状态',
    key: 'status',
    width: 100,
    render(row) {
      const status = getStatusMeta(row.status)
      return h(NTag, { type: status.type, size: 'small' }, { default: () => status.label })
    }
  },
  { title: '有效期至', key: 'expiresAt', width: 170, render: row => formatDisplayTime(row.expiresAt) },
  { title: '接受时间', key: 'acceptedAt', width: 170, render: row => formatDisplayTime(row.acceptedAt) },
  { title: '创建时间', key: 'createTime', width: 170, render: row => formatDisplayTime(row.createTime) },
  {
    title: '操作',
    key: 'actions',
    width: 190,
    fixed: 'right',
    render(row) {
      const buttons = [
        h(NButton, {
          size: 'small',
          onClick: () => copyText(buildAcceptLink(row.inviteCode), '邀请链接已复制')
        }, {
          icon: () => h(NIcon, null, { default: () => h(LinkOutline) }),
          default: () => '复制链接'
        })
      ]

      if (row.status === 0 && hasPermission('sys:dept:edit')) {
        buttons.push(h(NButton, {
          size: 'small',
          type: 'error',
          onClick: () => handleRevoke(row)
        }, {
          icon: () => h(NIcon, null, { default: () => h(TrashOutline) }),
          default: () => '撤销'
        }))
      }

      return h(NSpace, null, { default: () => buttons })
    }
  }
]

onMounted(async () => {
  await Promise.all([loadInvites(), loadRoles(), loadDeptTree()])
})

async function loadInvites() {
  loading.value = true
  try {
    tableData.value = await orgInviteApi.list(statusFilter.value === null ? undefined : { status: statusFilter.value })
  } finally {
    loading.value = false
  }
}

async function loadRoles() {
  try {
    roles.value = await roleApi.list()
  } catch (error) {
    roles.value = []
  }
}

async function loadDeptTree() {
  try {
    deptTree.value = await deptApi.tree()
  } catch (error) {
    deptTree.value = []
  }
}

function handleReset() {
  statusFilter.value = null
  loadInvites()
}

function handleOpenCreate() {
  resetForm()
  modalVisible.value = true
}

async function handleCreate() {
  const email = formData.email.trim()
  const phone = formData.phone.trim()

  if (!email && !phone) {
    message.warning('邮箱或手机号至少填写一项')
    return
  }
  if (!formData.deptId) {
    message.warning('请选择成员加入后的部门')
    return
  }
  if (formData.roleIds.length === 0) {
    message.warning('请选择成员加入后的角色')
    return
  }
  if (!formData.expiresAtTs || formData.expiresAtTs <= Date.now()) {
    message.warning('请选择晚于当前时间的有效期')
    return
  }

  submitLoading.value = true
  try {
    const invite = await orgInviteApi.create({
      email: email || undefined,
      phone: phone || undefined,
      deptId: formData.deptId,
      roleIds: formData.roleIds,
      expiresAt: formatLocalDateTime(formData.expiresAtTs)
    })
    modalVisible.value = false
    message.success('邀请已创建')
    await copyText(buildAcceptLink(invite.inviteCode), '邀请链接已复制')
    await loadInvites()
  } finally {
    submitLoading.value = false
  }
}

function handleRevoke(row: OrgInvite) {
  if (!row.id) {
    return
  }
  dialog.warning({
    title: '撤销邀请',
    content: `确认撤销邀请码 ${row.inviteCode}？`,
    positiveText: '撤销',
    negativeText: '取消',
    onPositiveClick: async () => {
      await orgInviteApi.revoke(row.id as number)
      message.success('邀请已撤销')
      await loadInvites()
    }
  })
}

function resetForm() {
  formData.email = ''
  formData.phone = ''
  formData.deptId = null
  formData.roleIds = []
  formData.expiresAtTs = defaultExpiresAt()
}

function defaultExpiresAt() {
  return Date.now() + DEFAULT_INVITE_DAYS * 24 * 60 * 60 * 1000
}

function buildAcceptLink(code?: string) {
  if (!code) {
    return ''
  }
  return `${window.location.origin}/org/invite/accept?code=${encodeURIComponent(code)}`
}

async function copyText(text: string | undefined, successMessage: string) {
  if (!text) {
    return
  }
  try {
    if (navigator.clipboard?.writeText) {
      await navigator.clipboard.writeText(text)
    } else {
      legacyCopy(text)
    }
    message.success(successMessage)
  } catch (error) {
    legacyCopy(text)
    message.success(successMessage)
  }
}

function legacyCopy(text: string) {
  const textarea = document.createElement('textarea')
  textarea.value = text
  textarea.style.position = 'fixed'
  textarea.style.left = '-9999px'
  document.body.appendChild(textarea)
  textarea.focus()
  textarea.select()
  document.execCommand('copy')
  document.body.removeChild(textarea)
}

function normalizeRoleIds(invite: OrgInvite) {
  if (invite.roleIdList?.length) {
    return invite.roleIdList
  }
  if (!invite.roleIds) {
    return []
  }
  return invite.roleIds
    .split(',')
    .map(id => Number(id.trim()))
    .filter(id => Number.isFinite(id))
}

function convertDeptOptions(depts: SysDept[]): TreeSelectOption[] {
  return depts
    .filter(dept => dept.id)
    .map(dept => ({
      key: dept.id as number,
      label: dept.deptName,
      children: dept.children?.length ? convertDeptOptions(dept.children) : undefined
    }))
}

function collectDeptNames(depts: SysDept[], map: Map<number, string>) {
  depts.forEach(dept => {
    if (dept.id) {
      map.set(dept.id, dept.deptName)
    }
    if (dept.children?.length) {
      collectDeptNames(dept.children, map)
    }
  })
}

function formatDisplayTime(value?: string) {
  if (!value) {
    return '-'
  }
  return value.replace('T', ' ').slice(0, 19)
}

function formatLocalDateTime(timestamp: number) {
  const date = new Date(timestamp)
  const pad = (value: number) => String(value).padStart(2, '0')
  return [
    date.getFullYear(),
    pad(date.getMonth() + 1),
    pad(date.getDate())
  ].join('-') + 'T' + [
    pad(date.getHours()),
    pad(date.getMinutes()),
    pad(date.getSeconds())
  ].join(':')
}

function getStatusMeta(status: number): { label: string; type: 'success' | 'error' | 'warning' | 'info' } {
  const statusMap: Record<number, { label: string; type: 'success' | 'error' | 'warning' | 'info' }> = {
    0: { label: '待接受', type: 'info' },
    1: { label: '已接受', type: 'success' },
    2: { label: '已撤销', type: 'error' },
    3: { label: '已过期', type: 'warning' }
  }
  return statusMap[status] || { label: '未知', type: 'warning' }
}
</script>

<style scoped>
.table-toolbar {
  display: flex;
  justify-content: flex-end;
  margin-bottom: 16px;
}

.invite-code {
  font-family: ui-monospace, SFMono-Regular, Menlo, Monaco, Consolas, monospace;
  font-size: 13px;
}

.modal-form {
  padding-top: 4px;
}

@media (max-width: 768px) {
  .table-toolbar {
    justify-content: flex-start;
  }
}
</style>
