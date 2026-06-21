import { request } from '@/utils/request';import type { ApiResponse } from '@/types/api'
export interface Member {id:string;systemNo:string;academicNo?:string;name:string;avatarUrl?:string;gender:string;memberType:string;status:string;directionId?:string;groupId?:string;joinDate:string;leaveDate?:string;phone?:string;email?:string;address?:string;remark?:string;idCardNo?:string;bankCardNo?:string;sensitiveVisible:boolean;version:number;profile:Record<string,any>}
export interface MemberForm extends Omit<Member,'id'|'version'|'profile'|'idCardNo'|'bankCardNo'|'sensitiveVisible'>{idCardNo?:string;bankCardNo?:string;sensitiveVisible?:boolean;version?:number;profile:any}
export interface PageResult{items:Member[];page:number;size:number;total:number;pages:number}
export interface OrgItem{id:string;directionId?:string;code:string;name:string;leaderMemberId?:string;leaderType?:'RESEARCH'|'BUSINESS';description?:string;sensitiveAuthorized?:boolean;sortOrder?:number;version:number}
export const listMembers=(params:Record<string,unknown>)=>request.get<never,ApiResponse<PageResult>>('/members',{params})
export const exportMembers=(ids:string[]=[])=>request.post<never,Blob>('/members/export',{ids},{responseType:'blob'})
export const getMember=(id:string)=>request.get<never,ApiResponse<Member>>(`/members/${id}`)
export const createMember=(data:MemberForm)=>request.post<never,ApiResponse<Member>>('/members',data)
export const updateMember=(id:string,data:MemberForm)=>request.put<never,ApiResponse<Member>>(`/members/${id}`,data)
export const deleteMember=(id:string)=>request.delete(`/members/${id}`)
export const uploadMemberAvatar=(id:string,file:File)=>{const data=new FormData();data.append('file',file);return request.post<never,ApiResponse<Member>>(`/members/${id}/avatar`,data)}
export const archiveMember=(id:string)=>request.put(`/members/${id}/archive`)
export const restoreMember=(id:string)=>request.put(`/members/${id}/restore`)
export const assignMember=(id:string,data:{directionId?:string;groupId?:string;responsibility:string;reason:string;version:number})=>request.put<never,ApiResponse<Member>>(`/members/${id}/assignment`,data)
export const assignmentHistory=(id:string)=>request.get<never,ApiResponse<Record<string,unknown>[]>>(`/members/${id}/assignment-history`)
export const revealSensitive=(id:string,data:{reason:string;fields:string[]})=>request.post<never,ApiResponse<Record<string,string>>>(`/members/${id}/sensitive/reveal`,data)
export const organization=()=>request.get<never,ApiResponse<{directions:OrgItem[];groups:OrgItem[];teamLeaderMemberId:string;teamVersion:number;canManageSensitive:boolean}>>('/organization')
export const createDirection=(data:Record<string,unknown>)=>request.post<never,ApiResponse<OrgItem>>('/organization/directions',data)
export const reorderDirections=(directionIds:string[])=>request.put('/organization/directions/order',{directionIds})
export const createGroup=(data:Record<string,unknown>)=>request.post<never,ApiResponse<OrgItem>>('/organization/groups',data)
export const setDirectionLeader=(id:string,data:{memberId:string;leaderType:'RESEARCH'|'BUSINESS';version:number})=>request.put(`/organization/directions/${id}/leader`,data)
export const setDirectionSensitiveAuthorization=(id:string,enabled:boolean)=>request.put(`/organization/directions/${id}/sensitive-authorization`,{enabled})
export const setGroupLeader=(id:string,data:{memberId:string;version:number})=>request.put(`/organization/groups/${id}/leader`,data)
export const setTeamLeader=(data:{memberId:string;version:number})=>request.put('/organization/team-leader',data)
export const deleteDirection=(id:string,version:number)=>request.delete(`/organization/directions/${id}`,{params:{version}})
export const deleteGroup=(id:string,version:number)=>request.delete(`/organization/groups/${id}`,{params:{version}})
