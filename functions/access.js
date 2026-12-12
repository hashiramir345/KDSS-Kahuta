"use strict";
// Pure policy helpers. No client-provided role or relationship is authoritative.
const ROLES = ["student", "teacher", "parent", "admin"];
const MODULES = {
  students: {scope:"student", fields:["name","classId","rollNumber","status"]},
  teachers: {scope:"admin", fields:["name","campusId","subjectId","classId"]},
  parents: {scope:"admin", fields:["name","campusId"]},
  classes: {scope:"class", fields:["name","section"]},
  subjects: {scope:"class", fields:["name","classId","subjectId"]},
  attendance: {scope:"student", fields:["studentId","classId","date","status"]},
  results: {scope:"student", fields:["studentId","classId","subjectId","exam","marks","maximum","published"]},
  assignments: {scope:"class", fields:["classId","subjectId","title","description","dueDate"]},
  submissions: {scope:"student", fields:["studentId","classId","assignmentId","title","description","status"]},
  materials: {scope:"class", fields:["classId","subjectId","title","description","url"]},
  timetables: {scope:"class", fields:["classId","subjectId","title","day","time"]},
  exams: {scope:"class", fields:["classId","subjectId","title","date"]},
  fees: {scope:"financial", fields:["studentId","title","amount","paid","dueDate"]},
  salaries: {scope:"financialAdmin", fields:["title","amount","paid","date"]},
  library: {scope:"student", fields:["studentId","title","dueDate","status"]},
  transport: {scope:"student", fields:["studentId","title","description"]},
  leave: {scope:"owner", fields:["studentId","ownerUid","title","description","date","status"]},
  messages: {scope:"message", fields:["studentId","classId","senderUid","recipientUid","description","date"]},
  notices: {scope:"public", fields:["title","description","date","published"]},
  events: {scope:"public", fields:["title","description","date","published","url"]},
  schoolPolicies: {scope:"public", fields:["title","description","published"]},
  admissions: {scope:"admin", fields:["name","guardian","classId","phone","email","status","campusId","date"]},
  teacherApplications: {scope:"admin", fields:["name","email","phone","classId","subjectId","description","status","campusId","date"]},
  staff: {scope:"admin", fields:["name","title","description"]},
};
const arr = v => Array.isArray(v) ? v.filter(x=>typeof x==="string" && x.length>0) : [];
function canRead(u,m){
  if(!Object.hasOwn(MODULES,m)) return false;
  if(MODULES[m].scope==="public") return true;
  if(!u || !ROLES.includes(u.role) || u.active!==true) return false;
  if(m==="salaries") return u.role==="admin" && arr(u.permissions).includes("finance");
  if(m==="fees") return ["student","parent"].includes(u.role) || (u.role==="admin" && arr(u.permissions).includes("finance"));
  if(MODULES[m].scope==="admin") return u.role==="admin";
  if(m==="messages") return ["teacher","parent"].includes(u.role);
  if(u.role==="teacher" && ["library","transport"].includes(m)) return false;
  return true;
}
function canWrite(u,m){
  if(!u || u.active!==true || !Object.hasOwn(MODULES,m)) return false;
  if(u.role==="admin") return !["messages","submissions","assignments","admissions","teacherApplications","teachers","parents","leave"].includes(m) && canRead(u,m);
  if(u.role==="teacher") return ["attendance","results","assignments","materials","exams","leave","messages"].includes(m);
  if(u.role==="student") return ["leave","submissions"].includes(m);
  if(u.role==="parent") return ["leave","messages"].includes(m);
  return false;
}
function allowedRow(u,m,r){
  if(!canRead(u,m))return false;
  const scope=MODULES[m].scope;
  if(scope==="public")return r.published===true || u?.role==="admin";
  if(scope==="message")return (r.senderUid===u.uid||r.recipientUid===u.uid) && (u.role==="teacher"?arr(u.classIds).includes(r.classId):arr(u.studentIds).includes(r.studentId));
  if(u.role==="admin")return true;
  if(scope==="owner")return r.ownerUid===u.uid;
  if(scope==="financial"||scope==="student"){
    const id=m==="students"?r.id:r.studentId;
    if(u.role==="teacher")return r.active!==false && arr(u.classIds).includes(r.classId) && (m!=="results" || arr(u.subjectIds).includes(r.subjectId)) && !["library","transport"].includes(m);
    return arr(u.studentIds).includes(id) && (m!=="results"||r.published===true);
  }
  if(scope==="class")return arr(u.classIds).includes(m==="classes"?r.id:r.classId) && (u.role!=="teacher"||m==="classes"||(m==="subjects"?arr(u.subjectIds).includes(r.id):!r.subjectId||arr(u.subjectIds).includes(r.subjectId)));
  return false;
}
function attendanceSummary(rows){const present=rows.filter(r=>r.status==="present").length, absent=rows.filter(r=>r.status==="absent").length;return {present,absent,percent:present+absent?Math.round(100*present/(present+absent)):null};}
module.exports={ROLES,MODULES,arr,canRead,canWrite,allowedRow,attendanceSummary};
