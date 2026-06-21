import { request } from '@/utils/request'
import type { ApiResponse,Me,TokenResponse } from '@/types/api'
export const login=(username:string,password:string)=>request.post<never,ApiResponse<TokenResponse>>('/auth/login',{username,password})
export const getMe=()=>request.get<never,ApiResponse<Me>>('/auth/me')
export const logout=(refreshToken:string)=>request.post('/auth/logout',{refreshToken})

