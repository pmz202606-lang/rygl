<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules, type UploadFile } from 'element-plus'
import { assignMember, createMember, deleteMember, exportMembers, getMember, listMembers, organization, updateMember, uploadMemberAvatar, type Member, type MemberForm, type OrgItem } from '@/api/member'
import { useAuthStore } from '@/stores/auth'
import { notifyMemberChanged } from '@/utils/dataSync'

const auth=useAuthStore(),route=useRoute(),router=useRouter(), loading=ref(false), dialog=ref(false), detailDialog=ref(false),assignDialog=ref(false), avatarDialog=ref(false), statusDialog=ref(false), formRef=ref<FormInstance>()
const rows=ref<Member[]>([]), total=ref(0), directions=ref<OrgItem[]>([]), groups=ref<OrgItem[]>([]),teamLeaderMemberId=ref('')
const selectedRows=ref<Member[]>([]),exporting=ref(false)
const query=reactive({keyword:'',memberType:'',status:'',page:1,size:20})
const blank=():MemberForm=>({systemNo:'',academicNo:'',name:'',gender:'OTHER',memberType:'MASTER',status:'ENROLLED',joinDate:new Date().toISOString().slice(0,10),phone:'',email:'',address:'',remark:'',profile:{degreeType:'机械专硕'}})
const form=reactive<MemberForm>(blank()), editing=ref('')
const detail=ref<Member>()
const pendingAvatar=ref<File>(),avatarPreview=ref('')
const avatarTarget=reactive({id:'',name:''})
const statusTarget=ref<Member>(),selectedStatus=ref('ENROLLED')
const assignment=reactive({id:'',name:'',directionId:undefined as string|undefined,groupId:undefined as string|undefined,responsibility:'MEMBER',reason:'',version:0})
const visibleGroups=computed(()=>groups.value.filter(g=>form.directionId?g.directionId===form.directionId:!g.directionId))
const assignmentGroups=computed(()=>groups.value.filter(g=>assignment.directionId?g.directionId===assignment.directionId:!g.directionId))
const isStudent=computed(()=>form.memberType==='MASTER'||form.memberType==='DOCTOR')
const mustCompleteProfile=computed(()=>Boolean(editing.value)&&(isStudent.value||editing.value===teamLeaderMemberId.value))
const memberCategories=['团队老师','工学博士','工程博士','机械专硕','机械学硕','能源专硕','能源学硕']
const memberCategory=computed({
  get:()=>form.memberType==='TEACHER'?'团队老师':form.profile.degreeType||(form.memberType==='DOCTOR'?'工学博士':'机械专硕'),
  set:(value:string)=>{if(value==='团队老师'){form.memberType='TEACHER';form.profile.degreeType=undefined}else if(value.endsWith('博士')){form.memberType='DOCTOR';form.profile.degreeType=value}else{form.memberType='MASTER';form.profile.degreeType=value}}
})
const examProgramOptions=['机械专硕','机械学硕','能源专硕','能源学硕']
const lifePlanOptions=computed(()=>form.memberType==='DOCTOR'?['高校','企业','考公']:['读博','企业','考公'])
const rules:FormRules={systemNo:[{required:true,message:'请输入系统编号'},{pattern:/^(?:[1-9]|[1-9]\d|[1-9]\d{2}|1000)$/,message:'系统编号必须为1至1000'}],name:[{required:true,message:'请输入姓名'}],joinDate:[{required:true,message:'请选择入组日期'}],email:[{type:'email',message:'邮箱格式不正确'}]}
const memberTypeLabel=(type:string,profile:Record<string,any>={})=>type==='TEACHER'?'团队老师':profile.degreeType??(type==='DOCTOR'?'工学博士':'机械专硕')
const statusLabel=(status:string)=>({EMPLOYED:'在职',ENROLLED:'在校',GRADUATED:'毕业',JOINT:'联合',EXTERNAL:'外聘'}[status]??status)

async function load(){loading.value=true;try{const r=await listMembers(query);rows.value=r.data.items;total.value=r.data.total}finally{loading.value=false}}
function selectRows(values:Member[]){selectedRows.value=values}
async function exportExcel(){exporting.value=true;try{const data=await exportMembers(selectedRows.value.map(item=>item.id));const url=URL.createObjectURL(data);const link=document.createElement('a');link.href=url;link.download=`科研团队成员信息-${new Date().toISOString().slice(0,10)}.xlsx`;document.body.appendChild(link);link.click();link.remove();URL.revokeObjectURL(url);ElMessage.success(selectedRows.value.length?`已导出 ${selectedRows.value.length} 名成员`:'已导出全部成员')}finally{exporting.value=false}}
async function loadOrg(){const r=await organization();directions.value=r.data.directions;groups.value=r.data.groups;teamLeaderMemberId.value=r.data.teamLeaderMemberId}
async function openDetail(rowOrId:Member|string){const member=typeof rowOrId==='string'?(await getMember(rowOrId)).data:rowOrId;detail.value=member;detailDialog.value=true;if(route.params.id!==member.id)router.replace(`/members/${member.id}`)}
function closeDetail(){detailDialog.value=false;if(route.params.id)router.replace('/members')}
function open(row?:Member){Object.assign(form,blank(),row??{});form.profile={...(row?.profile??{})};if(form.memberType!=='TEACHER'&&!form.profile.degreeType)form.profile.degreeType=form.memberType==='DOCTOR'?'工学博士':'机械专硕';editing.value=row?.id??'';pendingAvatar.value=undefined;avatarPreview.value=row?.avatarUrl??'';dialog.value=true}
function selectAvatar(file:UploadFile){if(!file.raw)return;if(file.raw.size>2*1024*1024){ElMessage.warning('头像不能超过 2MB');return}pendingAvatar.value=file.raw;avatarPreview.value=URL.createObjectURL(file.raw)}
function selectExamProgram(value:string){if(value==='OTHER')form.profile.examFirstChoiceProgram=''}
function changeFreshGraduate(value:boolean){if(value)form.profile.workExperience=''}
function openAvatar(row:Member){Object.assign(avatarTarget,{id:row.id,name:row.name});pendingAvatar.value=undefined;avatarPreview.value=row.avatarUrl??'';avatarDialog.value=true}
async function saveAvatar(){if(!pendingAvatar.value){ElMessage.warning('请选择头像');return}await uploadMemberAvatar(avatarTarget.id,pendingAvatar.value);notifyMemberChanged();ElMessage.success('头像已更新');avatarDialog.value=false;await load()}
const hasValue=(value:unknown)=>value!==undefined&&value!==null&&(typeof value!=='string'||value.trim()!=='')
function incompleteFields(){const fields:[string,unknown][]=[['学号/工号',form.academicNo],['联系电话',form.phone],['邮箱',form.email],['加入团队时间',form.joinDate],['个人相片',avatarPreview.value||pendingAvatar.value]];if(isStudent.value){fields.push(['年级',form.profile.grade],['组织方向',form.directionId],['小组',form.groupId],['研究任务',form.profile.researchInterest],['参与项目',form.profile.researchTopic],['本科学校',form.profile.undergraduateSchool],['本科专业',form.profile.undergraduateMajor],['本科毕业时间',form.profile.undergraduateGraduationDate],['本科排名',form.profile.undergraduateRank],['本科人数',form.profile.undergraduateCohortSize],['考研第一志愿学校',form.profile.firstChoiceSchool],['考研第一志愿',form.profile.examFirstChoiceProgram],['考研总分',form.profile.examTotalScore],['考研英语',form.profile.examEnglish],['考研数学',form.profile.examMath],['四级成绩',form.profile.cet4Score],['六级成绩',form.profile.cet6Score],['身份证号码',form.idCardNo],['银行卡号',form.bankCardNo],['父亲姓名',form.profile.fatherName],['父亲联系方式',form.profile.fatherContact],['母亲姓名',form.profile.motherName],['母亲联系方式',form.profile.motherContact],['家庭地址',form.address],['人生规划',form.profile.lifePlan],['是否应届生',form.profile.isFreshGraduate],['备注',form.remark]);if(form.memberType==='DOCTOR')fields.push(['硕士毕业学校',form.profile.masterSchool],['硕士毕业专业',form.profile.masterMajor],['硕士毕业时间',form.profile.masterGraduationDate],['硕士科研成果',form.profile.masterResearchAchievements]);if(form.profile.isFreshGraduate===false)fields.push(['工作经历',form.profile.workExperience])}else{fields.push(['研究方向',form.profile.researchInterest],['职称',form.profile.title],['身份证号码',form.idCardNo],['银行卡号',form.bankCardNo])}return fields.filter(([,value])=>!hasValue(value)).map(([label])=>label)}
async function save(){
  await formRef.value?.validate()
  if(mustCompleteProfile.value){const missing=incompleteFields();if(missing.length){ElMessage.warning(`请完善：${missing.join('、')}`);return}}
  const isNew=!editing.value
  const response=editing.value?await updateMember(editing.value,form):await createMember(form)
  try{if(pendingAvatar.value)await uploadMemberAvatar(response.data.id,pendingAvatar.value)}catch(error){if(isNew)await deleteMember(response.data.id).catch(()=>undefined);throw error}
  notifyMemberChanged();ElMessage.success('保存成功');dialog.value=false;await load()
}
async function remove(row:Member){await ElMessageBox.confirm(`确认永久删除成员“${row.name}”？删除后该成员将不再出现在成员和组织列表中。`,'删除成员',{type:'error',confirmButtonText:'确认删除',cancelButtonText:'取消'});await deleteMember(row.id);notifyMemberChanged();ElMessage.success('成员已删除');await load()}
function openStatus(row:Member){statusTarget.value=row;selectedStatus.value=row.status;statusDialog.value=true}
async function saveStatus(){if(!statusTarget.value)return;const row=statusTarget.value;await updateMember(row.id,{...row,status:selectedStatus.value,profile:row.profile,version:row.version});notifyMemberChanged();ElMessage.success('成员状态已更新，组织架构已同步');statusDialog.value=false;await load()}
function openAssign(row:Member){Object.assign(assignment,{id:row.id,name:row.name,directionId:row.directionId,groupId:row.groupId,responsibility:'MEMBER',reason:'',version:row.version});assignDialog.value=true}
async function saveAssignment(){if(!assignment.reason.trim()){ElMessage.warning('请填写调整原因');return}await assignMember(assignment.id,assignment);notifyMemberChanged();ElMessage.success('组织归属已调整，组织架构已同步');assignDialog.value=false;await load()}
onMounted(async()=>{await Promise.all([load(),loadOrg()]);if(typeof route.params.id==='string')await openDetail(route.params.id)})
</script>

<template>
  <div class="page">
    <div class="page-head"><div><h2>成员管理</h2><p class="muted">成员档案、类型资料与组织归属</p></div><el-space><el-button :loading="exporting" @click="exportExcel">{{selectedRows.length?`导出已选（${selectedRows.length}）`:'导出全部成员'}}</el-button><el-button v-if="auth.can('member:create')" type="primary" @click="open()">新增成员</el-button></el-space></div>
    <div class="panel filters"><el-input v-model="query.keyword" placeholder="姓名、系统编号或学号/工号" clearable/><el-select v-model="query.memberType" placeholder="成员类型" clearable><el-option label="硕士生" value="MASTER"/><el-option label="博士生" value="DOCTOR"/><el-option label="团队老师" value="TEACHER"/></el-select><el-select v-model="query.status" placeholder="成员状态" clearable><el-option label="在职" value="EMPLOYED"/><el-option label="在校" value="ENROLLED"/><el-option label="毕业" value="GRADUATED"/><el-option label="联合" value="JOINT"/><el-option label="外聘" value="EXTERNAL"/></el-select><el-button type="primary" @click="query.page=1;load()">查询</el-button></div>
    <div class="panel">
      <el-table v-loading="loading" :data="rows" @selection-change="selectRows">
        <el-table-column type="selection" width="48"/>
        <el-table-column label="头像" width="78"><template #default="s"><el-avatar class="detail-link" :size="48" :src="s.row.avatarUrl" @click="openDetail(s.row)">{{s.row.name.slice(0,1)}}</el-avatar></template></el-table-column>
        <el-table-column prop="systemNo" label="系统编号"/><el-table-column prop="academicNo" label="学号/工号"/><el-table-column label="姓名"><template #default="s"><el-button link type="primary" @click="openDetail(s.row)">{{s.row.name}}</el-button></template></el-table-column>
        <el-table-column label="类型"><template #default="s">{{memberTypeLabel(s.row.memberType,s.row.profile)}}</template></el-table-column><el-table-column label="状态"><template #default="s"><el-tag effect="plain">{{statusLabel(s.row.status)}}</el-tag></template></el-table-column>
        <el-table-column prop="phone" label="电话"/><el-table-column prop="email" label="邮箱"/>
        <el-table-column label="操作" width="330"><template #default="s"><el-button v-if="auth.can('member:update')" link type="primary" @click="openAvatar(s.row)">头像</el-button><el-button v-if="auth.can('member:update')" link type="primary" @click="openStatus(s.row)">状态</el-button><el-button v-if="auth.can('member:update')" link type="primary" @click="open(s.row)">编辑</el-button><el-button v-if="auth.can('organization:assign')" link type="primary" @click="openAssign(s.row)">调整组织</el-button><el-button v-if="auth.can('member:delete')" link type="danger" @click="remove(s.row)">删除</el-button></template></el-table-column>
      </el-table>
      <el-pagination v-model:current-page="query.page" v-model:page-size="query.size" :total="total" layout="total, prev, pager, next" @change="load"/>
    </div>

    <el-dialog v-model="dialog" :title="editing?'编辑成员':'新增成员'" width="1060px" top="4vh" class="member-form-dialog" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="190px" class="member-form">
        <section class="form-section basic-section">
          <div class="section-heading"><span>基础信息</span><small>成员身份与团队归属</small></div>
          <div class="member-photo-upload">
            <el-upload :auto-upload="false" :show-file-list="false" accept="image/jpeg,image/png" :on-change="selectAvatar">
              <el-avatar :size="88" :src="avatarPreview">{{form.name?.slice(0,1)||'照'}}</el-avatar>
            </el-upload>
            <strong><span v-if="mustCompleteProfile" class="required-mark">*</span> 个人相片</strong>
            <small>点击头像上传<br>JPG/PNG，最大 2MB</small>
          </div>
          <el-row :gutter="24">
            <el-col :span="12"><el-form-item label="姓名" prop="name"><el-input v-model="form.name"/></el-form-item></el-col>
            <el-col :span="12"><el-form-item label="系统编号" prop="systemNo"><el-input v-model="form.systemNo" placeholder="1-1000"/></el-form-item></el-col>
            <el-col :span="12"><el-form-item label="成员类别"><el-select v-model="memberCategory"><el-option v-for="item in memberCategories" :key="item" :label="item" :value="item"/></el-select></el-form-item></el-col>
            <el-col :span="12"><el-form-item :label="isStudent?'年级':'进入团队时间'">
              <el-input v-if="isStudent" v-model="form.profile.grade" placeholder="例如：2025级"/>
              <el-date-picker v-else v-model="form.joinDate" type="date" value-format="YYYY-MM-DD"/>
            </el-form-item></el-col>
            <el-col :span="12"><el-form-item label="组织方向"><el-select v-model="form.directionId" clearable @change="form.groupId=undefined"><el-option v-for="d in directions" :key="d.id" :label="d.name" :value="d.id"/></el-select></el-form-item></el-col>
            <el-col :span="12"><el-form-item label="小组"><el-select v-model="form.groupId" clearable><el-option v-for="g in visibleGroups" :key="g.id" :label="g.name" :value="g.id"/></el-select></el-form-item></el-col>
            <el-col :span="12"><el-form-item label="电话"><el-input v-model="form.phone"/></el-form-item></el-col>
            <el-col :span="12"><el-form-item label="邮箱" prop="email"><el-input v-model="form.email"/></el-form-item></el-col>
            <el-col :span="12"><el-form-item label="学号/工号"><el-input v-model="form.academicNo"/></el-form-item></el-col>
            <el-col v-if="isStudent" :span="12"><el-form-item label="加入团队时间" prop="joinDate"><el-date-picker v-model="form.joinDate" type="date" value-format="YYYY-MM-DD"/></el-form-item></el-col>
            <el-col :span="24"><el-form-item :label="isStudent?'研究任务':'研究方向'"><el-input v-model="form.profile.researchInterest" :placeholder="isStudent?'学生个人研究任务':'成员个人研究方向'"/></el-form-item></el-col>
            <el-col v-if="!isStudent" :span="12"><el-form-item label="职称"><el-input v-model="form.profile.title"/></el-form-item></el-col>
            <el-col v-if="isStudent" :span="24"><el-form-item label="参与项目"><el-input v-model="form.profile.researchTopic" type="textarea" :rows="2" maxlength="500" show-word-limit/></el-form-item></el-col>
          </el-row>
        </section>

        <section class="form-section secure-section">
          <div class="section-heading"><span>{{isStudent?'学习经历与详细档案':'身份档案'}}</span><small>该部分内容仅有团队负责人可见</small></div>
          <el-row :gutter="24">
            <template v-if="isStudent">
              <el-col :span="12"><el-form-item label="本科学校"><el-input v-model="form.profile.undergraduateSchool"/></el-form-item></el-col>
              <el-col :span="12"><el-form-item label="本科专业"><el-input v-model="form.profile.undergraduateMajor"/></el-form-item></el-col>
              <el-col :span="12"><el-form-item label="本科毕业时间"><el-date-picker v-model="form.profile.undergraduateGraduationDate" type="date" value-format="YYYY-MM-DD"/></el-form-item></el-col>
              <el-col :span="12"><el-form-item label="本科排名 / 人数"><div class="score-pair"><el-input-number v-model="form.profile.undergraduateRank" :min="1" controls-position="right"/><span>/</span><el-input-number v-model="form.profile.undergraduateCohortSize" :min="1" controls-position="right"/></div></el-form-item></el-col>

              <el-col :span="12"><el-form-item label="考研第一志愿学校"><el-input v-model="form.profile.firstChoiceSchool"/></el-form-item></el-col>
              <el-col :span="12"><el-form-item label="考研第一志愿"><el-select v-model="form.profile.examFirstChoiceProgram" clearable filterable allow-create default-first-option placeholder="选择或直接输入其他专业" @change="selectExamProgram"><el-option v-for="item in examProgramOptions" :key="item" :label="item" :value="item"/><el-option label="其他专业（自行填写）" value="OTHER"/></el-select></el-form-item></el-col>
              <el-col :span="12"><el-form-item label="考研总分 / 英语 / 数学"><div class="score-pair score-triple"><el-input-number v-model="form.profile.examTotalScore" :min="0" :max="500" controls-position="right"/><span>/</span><el-input-number v-model="form.profile.examEnglish" :min="0" :max="100" controls-position="right"/><span>/</span><el-input-number v-model="form.profile.examMath" :min="0" :max="150" controls-position="right"/></div></el-form-item></el-col>
              <el-col :span="12"><el-form-item label="四级 / 六级"><div class="score-pair"><el-input-number v-model="form.profile.cet4Score" :min="0" :max="710" controls-position="right"/><span>/</span><el-input-number v-model="form.profile.cet6Score" :min="0" :max="710" controls-position="right"/></div></el-form-item></el-col>

              <template v-if="form.memberType==='DOCTOR'">
                <el-col :span="12"><el-form-item label="硕士毕业学校"><el-input v-model="form.profile.masterSchool"/></el-form-item></el-col>
                <el-col :span="12"><el-form-item label="硕士毕业专业"><el-input v-model="form.profile.masterMajor"/></el-form-item></el-col>
                <el-col :span="12"><el-form-item label="硕士毕业时间"><el-date-picker v-model="form.profile.masterGraduationDate" type="date" value-format="YYYY-MM-DD"/></el-form-item></el-col>
                <el-col :span="24"><el-form-item label="硕士科研成果"><el-input v-model="form.profile.masterResearchAchievements" type="textarea" :rows="2" maxlength="1000" show-word-limit/></el-form-item></el-col>
              </template>
            </template>

            <el-col :span="12"><el-form-item label="身份证号码"><el-input v-model="form.idCardNo" placeholder="保存后加密，脱敏值不修改"/></el-form-item></el-col>
            <el-col :span="12"><el-form-item label="银行卡号"><el-input v-model="form.bankCardNo" placeholder="保存后加密，脱敏值不修改"/></el-form-item></el-col>
            <template v-if="isStudent">
              <el-col :span="12"><el-form-item label="父亲姓名"><el-input v-model="form.profile.fatherName"/></el-form-item></el-col>
              <el-col :span="12"><el-form-item label="父亲联系方式"><el-input v-model="form.profile.fatherContact" placeholder="保存后加密"/></el-form-item></el-col>
              <el-col :span="12"><el-form-item label="母亲姓名"><el-input v-model="form.profile.motherName"/></el-form-item></el-col>
              <el-col :span="12"><el-form-item label="母亲联系方式"><el-input v-model="form.profile.motherContact" placeholder="保存后加密"/></el-form-item></el-col>
              <el-col :span="24"><el-form-item label="家庭地址"><el-input v-model="form.address"/></el-form-item></el-col>
              <el-col :span="12"><el-form-item label="人生规划"><el-select v-model="form.profile.lifePlan" clearable allow-create filterable><el-option v-for="item in lifePlanOptions" :key="item" :label="item" :value="item"/></el-select></el-form-item></el-col>
              <el-col :span="12"><el-form-item label="是否应届生"><el-radio-group v-model="form.profile.isFreshGraduate" @change="changeFreshGraduate"><el-radio :value="true">是</el-radio><el-radio :value="false">否</el-radio></el-radio-group></el-form-item></el-col>
              <el-col v-if="form.profile.isFreshGraduate===false" :span="24"><el-form-item label="工作经历"><el-input v-model="form.profile.workExperience" type="textarea" :rows="3" maxlength="2000" show-word-limit placeholder="请填写工作单位、岗位及工作时间"/></el-form-item></el-col>
              <el-col :span="24"><el-form-item label="备注"><el-input v-model="form.remark" type="textarea" :rows="2"/></el-form-item></el-col>
            </template>
          </el-row>
        </section>
      </el-form>
      <template #footer><el-button @click="dialog=false">取消</el-button><el-button type="primary" @click="save">保存</el-button></template>
    </el-dialog>

    <el-dialog v-model="detailDialog" title="成员档案" width="860px" @closed="closeDetail"><div v-if="detail" class="member-detail"><div class="detail-head"><el-avatar :size="76" :src="detail.avatarUrl">{{detail.name.slice(0,1)}}</el-avatar><div><h3>{{detail.name}}</h3><p>{{detail.systemNo}} · {{memberTypeLabel(detail.memberType)}} · {{statusLabel(detail.status)}}</p></div></div><el-descriptions :column="2" border><el-descriptions-item label="联系电话">{{detail.phone||'—'}}</el-descriptions-item><el-descriptions-item label="邮箱">{{detail.email||'—'}}</el-descriptions-item><el-descriptions-item label="加入日期">{{detail.joinDate}}</el-descriptions-item><el-descriptions-item v-if="detail.memberType!=='TEACHER'" label="年级">{{detail.profile.grade||'—'}}</el-descriptions-item><el-descriptions-item v-if="detail.memberType!=='TEACHER'" label="研究任务" :span="2">{{detail.profile.researchInterest||'—'}}</el-descriptions-item><el-descriptions-item v-if="detail.memberType!=='TEACHER'" label="参与项目" :span="2">{{detail.profile.researchTopic||'—'}}</el-descriptions-item><template v-if="detail.memberType!=='TEACHER'"><el-descriptions-item label="本科经历">{{detail.profile.undergraduateSchool||'—'}} / {{detail.profile.undergraduateMajor||'—'}}</el-descriptions-item><el-descriptions-item label="本科毕业时间">{{detail.profile.undergraduateGraduationDate||'—'}}</el-descriptions-item><el-descriptions-item v-if="detail.memberType==='DOCTOR'" label="硕士经历">{{detail.profile.masterSchool||'—'}} / {{detail.profile.masterMajor||'—'}}</el-descriptions-item><el-descriptions-item v-if="detail.memberType==='DOCTOR'" label="硕士毕业时间">{{detail.profile.masterGraduationDate||'—'}}</el-descriptions-item><el-descriptions-item label="四级 / 六级">{{detail.profile.cet4Score??'—'}} / {{detail.profile.cet6Score??'—'}}</el-descriptions-item><el-descriptions-item label="本科排名 / 人数">{{detail.profile.undergraduateRank??'—'}} / {{detail.profile.undergraduateCohortSize??'—'}}</el-descriptions-item><el-descriptions-item label="学位类型">{{detail.profile.degreeType||'—'}}</el-descriptions-item><el-descriptions-item label="英语 / 数学">{{detail.profile.examEnglish??'—'}} / {{detail.profile.examMath??'—'}}</el-descriptions-item></template><el-descriptions-item label="身份证号码">{{detail.idCardNo||'—'}}</el-descriptions-item><el-descriptions-item label="银行卡号">{{detail.bankCardNo||'—'}}</el-descriptions-item><template v-if="detail.memberType!=='TEACHER'"><el-descriptions-item label="父亲信息">{{detail.profile.fatherName||'—'}} / {{detail.profile.fatherContact||'—'}}</el-descriptions-item><el-descriptions-item label="母亲信息">{{detail.profile.motherName||'—'}} / {{detail.profile.motherContact||'—'}}</el-descriptions-item><el-descriptions-item label="家庭地址" :span="2">{{detail.address||'—'}}</el-descriptions-item><el-descriptions-item label="人生规划" :span="2">{{detail.profile.lifePlan||'—'}}</el-descriptions-item></template></el-descriptions></div><template #footer><el-button @click="detailDialog=false">关闭</el-button><el-button v-if="detail&&auth.can('member:update')" type="primary" @click="detailDialog=false;open(detail)">编辑</el-button></template></el-dialog>

    <el-dialog v-model="assignDialog" title="调整组织归属" width="520px"><el-form label-width="100px"><el-form-item label="成员">{{assignment.name}}</el-form-item><el-form-item label="研究方向"><el-select v-model="assignment.directionId" clearable @change="assignment.groupId=undefined"><el-option v-for="d in directions" :key="d.id" :label="d.name" :value="d.id"/></el-select></el-form-item><el-form-item label="小组"><el-select v-model="assignment.groupId" clearable><el-option v-for="g in assignmentGroups" :key="g.id" :label="g.name" :value="g.id"/></el-select></el-form-item><el-form-item label="职责"><el-select v-model="assignment.responsibility"><el-option label="成员" value="MEMBER"/><el-option label="方向负责人" value="DIRECTION_LEADER"/><el-option label="小组负责人" value="GROUP_LEADER"/></el-select></el-form-item><el-form-item label="调整原因" required><el-input v-model="assignment.reason" type="textarea" maxlength="500" show-word-limit/></el-form-item></el-form><template #footer><el-button @click="assignDialog=false">取消</el-button><el-button type="primary" @click="saveAssignment">确认调整</el-button></template></el-dialog>
    <el-dialog v-model="avatarDialog" title="设置个人头像" width="420px"><div class="avatar-editor"><el-avatar :size="92" :src="avatarPreview">{{avatarTarget.name.slice(0,1)}}</el-avatar><el-upload :auto-upload="false" :show-file-list="false" accept="image/jpeg,image/png" :on-change="selectAvatar"><el-button type="primary">选择图片</el-button></el-upload><p class="muted">JPG/PNG，最大 2MB，将自动缩放</p></div><template #footer><el-button @click="avatarDialog=false">取消</el-button><el-button type="primary" @click="saveAvatar">保存头像</el-button></template></el-dialog>
    <el-dialog v-model="statusDialog" title="设置成员状态" width="420px"><el-form label-width="90px"><el-form-item label="成员">{{statusTarget?.name}}</el-form-item><el-form-item label="状态"><el-select v-model="selectedStatus"><el-option label="在职" value="EMPLOYED"/><el-option label="在校" value="ENROLLED"/><el-option label="毕业" value="GRADUATED"/><el-option label="联合" value="JOINT"/><el-option label="外聘" value="EXTERNAL"/></el-select></el-form-item></el-form><template #footer><el-button @click="statusDialog=false">取消</el-button><el-button type="primary" @click="saveStatus">保存</el-button></template></el-dialog>
  </div>
</template>

<style scoped>
.filters{display:grid;grid-template-columns:2fr 1fr 1fr auto;gap:12px;margin-bottom:16px}.el-pagination{margin-top:18px;justify-content:flex-end}.el-select,.el-date-editor{width:100%}.avatar-editor{text-align:center;padding:12px}.avatar-editor .el-avatar{display:block;margin:0 auto 16px}.avatar-editor p{font-size:12px}.detail-link{cursor:pointer}.score-pair{display:flex;align-items:center;gap:9px;width:100%}.score-pair .el-input-number{width:calc(50% - 12px)}.detail-head{display:flex;align-items:center;gap:16px;margin-bottom:20px}.detail-head h3{margin:0 0 6px;font-size:20px}.detail-head p{margin:0;color:#8490a4}.privacy-hint{margin-top:16px}.member-detail :deep(.el-descriptions__label){width:120px}
.member-form{padding:0 2px}.form-section{position:relative;border:1px solid #d9e2f1;border-radius:10px;padding:20px 22px 4px;margin-bottom:18px;background:#fff}.basic-section{padding-right:150px}.secure-section{background:#fbfcff;border-color:#c6d5ee}.section-heading{display:flex;align-items:baseline;gap:12px;margin:-2px 0 20px;padding-bottom:11px;border-bottom:1px solid #e5eaf2;color:#18243a}.section-heading span{font-size:17px;font-weight:700}.section-heading small{font-size:12px;color:#8490a4;font-weight:400}.member-form :deep(.el-form-item){margin-bottom:18px}.member-form :deep(.el-form-item__label){font-weight:500;color:#4d596d}.member-form :deep(.el-input-number .el-input__inner){text-align:left}.member-photo-upload{position:absolute;top:18px;right:22px;width:105px;text-align:center}.member-photo-upload :deep(.el-upload){display:block}.member-photo-upload .el-avatar{cursor:pointer;border:3px solid #fff;box-shadow:0 3px 14px rgba(35,63,112,.18);background:#dfe8f7;color:#526786;font-size:25px}.member-photo-upload strong{display:block;margin-top:7px;font-size:13px;color:#344057}.member-photo-upload small{display:block;margin-top:3px;font-size:11px;line-height:1.45;color:#8b96a8}.required-mark{color:#f56c6c}
@media(max-width:900px){.filters{grid-template-columns:1fr}.member-form :deep(.el-col-12){max-width:100%;flex:0 0 100%}.form-section{padding:16px 12px 2px}.basic-section{padding-top:128px}.member-photo-upload{top:15px;right:calc(50% - 52px)}.section-heading{align-items:flex-start;flex-direction:column;gap:3px}}
.member-form :deep(.el-form-item__label){white-space:nowrap}.score-triple .el-input-number{width:calc(33.333% - 12px)}
:deep(.el-avatar img){width:100%!important;height:100%!important;object-fit:cover!important;object-position:center!important}
</style>
