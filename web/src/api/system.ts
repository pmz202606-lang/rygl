import { request } from '@/utils/request'
import type { ApiResponse } from '@/types/api'
export interface UserView{id:string;username:string;displayName:string;memberId?:string;status:string;roles:string[];version:number}
export interface Role{id:string;code:string;name:string;description:string}
export interface Permission{id:string;code:string;name:string;type:string;path?:string;method?:string}
export const listUsers=()=>request.get<never,ApiResponse<UserView[]>>('/users')
export const createUser=(data:{username:string;initialPassword:string;displayName:string;roleIds:number[]})=>request.post<never,ApiResponse<UserView>>('/users',data)
export const bindUserMember=(id:string,memberId:string|undefined,version:number)=>request.put<never,ApiResponse<UserView>>(`/users/${id}/member`,{memberId:memberId||null,version})
export const deleteStudentUser=(id:string,version:number)=>request.delete(`/users/${id}`,{params:{version}})
export const listRoles=()=>request.get<never,ApiResponse<Role[]>>('/roles')
export const listPermissions=()=>request.get<never,ApiResponse<Permission[]>>('/permissions')
