import { defineStore } from 'pinia'
import { computed,ref } from 'vue'
import * as api from '@/api/auth'
import { setAccessToken } from '@/utils/request'
import type { Me } from '@/types/api'
export const useAuthStore=defineStore('auth',()=>{
 const me=ref<Me|null>(null);const refreshToken=ref(sessionStorage.getItem('refreshToken')??'')
 const authenticated=computed(()=>!!me.value)
 const can=(permission:string)=>me.value?.permissions.includes(permission)??false
 async function signIn(username:string,password:string){const response=await api.login(username,password);setAccessToken(response.data.accessToken);refreshToken.value=response.data.refreshToken;sessionStorage.setItem('refreshToken',response.data.refreshToken);me.value=(await api.getMe()).data}
 async function signOut(){if(refreshToken.value)await api.logout(refreshToken.value).catch(()=>undefined);setAccessToken('');sessionStorage.removeItem('refreshToken');refreshToken.value='';me.value=null}
 return{me,authenticated,can,signIn,signOut}
})

