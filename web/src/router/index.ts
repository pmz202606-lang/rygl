import { createRouter,createWebHistory } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
const router=createRouter({history:createWebHistory(),routes:[
 {path:'/login',component:()=>import('@/views/LoginView.vue'),meta:{public:true}},
 {path:'/',component:()=>import('@/layouts/MainLayout.vue'),children:[
  {path:'',redirect:'/dashboard'},{path:'dashboard',component:()=>import('@/views/DashboardView.vue')},
  {path:'members',component:()=>import('@/views/member/MemberView.vue'),meta:{permission:'member:read'}},
  {path:'members/:id',component:()=>import('@/views/member/MemberView.vue'),meta:{permission:'member:read'}},
  {path:'organization',component:()=>import('@/views/organization/OrganizationView.vue'),meta:{permission:'organization:read'}},
  {path:'users',component:()=>import('@/views/system/UserView.vue'),meta:{permission:'system:user:read'}},
  {path:'roles',component:()=>import('@/views/system/RoleView.vue'),meta:{permission:'system:role:read'}}
 ]},{path:'/:pathMatch(.*)*',redirect:'/dashboard'}]})
router.beforeEach(to=>{const auth=useAuthStore();if(to.meta.public)return true;if(!auth.authenticated)return '/login';const p=to.meta.permission as string|undefined;if(p&&!auth.can(p))return '/dashboard';return true})
export default router
