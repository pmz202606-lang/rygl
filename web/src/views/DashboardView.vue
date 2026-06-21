<script setup lang="ts">
import { useAuthStore } from '@/stores/auth'
const auth = useAuthStore()
</script>
<template><div class="page"><div class="page-head"><div><h2>工作台</h2><p class="muted">欢迎回来，{{auth.me?.displayName}}</p></div></div><div class="cards"><div class="panel"><small>当前角色</small><strong>{{auth.me?.roles.join('、')||'未分配'}}</strong></div><div class="panel"><small>成员数据范围</small><strong>{{auth.me?.memberDataScopes.join('、')||'无'}}</strong></div><div class="panel"><small>已授予权限</small><strong>{{auth.me?.permissions.length??0}}</strong></div></div><div class="panel notice"><h3>成员与组织模块已接入</h3><p>可从左侧进入成员管理和组织架构，数据由真实 API 与 MySQL 提供，并受当前账号权限范围约束。</p></div></div></template>
<style scoped>.cards{display:grid;grid-template-columns:repeat(3,1fr);gap:16px;margin-bottom:18px}.cards .panel{display:grid;gap:12px}.cards strong{font-size:22px}.notice h3{margin-top:0}@media(max-width:900px){.cards{grid-template-columns:1fr}}</style>
