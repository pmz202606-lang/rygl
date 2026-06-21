<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { listRoles, listPermissions, type Role, type Permission } from '@/api/system'
const roles = ref<Role[]>([])
const permissions = ref<Permission[]>([])
onMounted(async () => { [roles.value, permissions.value] = await Promise.all([listRoles().then(r => r.data), listPermissions().then(r => r.data)]) })
</script>
<template><div class="page"><div class="page-head"><div><h2>角色与权限</h2><p class="muted">组织职责与系统角色保持分离</p></div></div><el-row :gutter="16"><el-col :span="9"><div class="panel"><h3>预置角色</h3><el-table :data="roles"><el-table-column prop="name" label="名称"/><el-table-column prop="code" label="编码"/></el-table></div></el-col><el-col :span="15"><div class="panel"><h3>权限清单</h3><el-table :data="permissions"><el-table-column prop="name" label="名称"/><el-table-column prop="code" label="权限码"/><el-table-column prop="type" label="类型" width="90"/></el-table></div></el-col></el-row></div></template>
