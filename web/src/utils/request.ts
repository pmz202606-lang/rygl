import axios from 'axios'
import { ElMessage } from 'element-plus'
let accessToken = ''
export const setAccessToken=(value:string)=>{accessToken=value}
export const request=axios.create({baseURL:'/api/v1',timeout:10000,withCredentials:true})
request.interceptors.request.use(config=>{if(accessToken)config.headers.Authorization=`Bearer ${accessToken}`;return config})
request.interceptors.response.use(r=>r.data,error=>{const message=error.response?.data?.message??'网络请求失败';ElMessage.error(message);return Promise.reject(error)})

