import request from '@/utils/request'

export function getDepartmentTree() {
  return request({
    url: '/department/tree',
    method: 'get'
  })
}

export function getDepartmentList() {
  return request({
    url: '/department/list',
    method: 'get'
  })
}

export function getDepartment(id) {
  return request({
    url: `/department/${id}`,
    method: 'get'
  })
}

export function createDepartment(data) {
  return request({
    url: '/department',
    method: 'post',
    data
  })
}

export function updateDepartment(data) {
  return request({
    url: '/department',
    method: 'put',
    data
  })
}

export function deleteDepartment(id) {
  return request({
    url: `/department/${id}`,
    method: 'delete'
  })
}

export function getPositionPage(params) {
  return request({
    url: '/position/page',
    method: 'get',
    params
  })
}

export function getPositionList() {
  return request({
    url: '/position/list',
    method: 'get'
  })
}

export function getActivePositions() {
  return request({
    url: '/position/active',
    method: 'get'
  })
}

export function getPosition(id) {
  return request({
    url: `/position/${id}`,
    method: 'get'
  })
}

export function createPosition(data) {
  return request({
    url: '/position',
    method: 'post',
    data
  })
}

export function updatePosition(data) {
  return request({
    url: '/position',
    method: 'put',
    data
  })
}

export function closePosition(id) {
  return request({
    url: `/position/close/${id}`,
    method: 'put'
  })
}

export function reopenPosition(id) {
  return request({
    url: `/position/reopen/${id}`,
    method: 'put'
  })
}

export function deletePosition(id) {
  return request({
    url: `/position/${id}`,
    method: 'delete'
  })
}

export function getPositionStats() {
  return request({
    url: '/position/stats',
    method: 'get'
  })
}

export function getResumePage(params) {
  return request({
    url: '/resume/page',
    method: 'get',
    params
  })
}

export function getResumeList() {
  return request({
    url: '/resume/list',
    method: 'get'
  })
}

export function getResume(id) {
  return request({
    url: `/resume/${id}`,
    method: 'get'
  })
}

export function createResume(data) {
  return request({
    url: '/resume',
    method: 'post',
    data
  })
}

export function updateResume(data) {
  return request({
    url: '/resume',
    method: 'put',
    data
  })
}

export function updateResumeStatus(id, status) {
  return request({
    url: `/resume/status/${id}`,
    method: 'put',
    params: { status }
  })
}

export function deleteResume(id) {
  return request({
    url: `/resume/${id}`,
    method: 'delete'
  })
}

export function addResumeTag(resumeId, tag) {
  return request({
    url: '/resume/tag/add',
    method: 'put',
    params: { resumeId, tag }
  })
}

export function removeResumeTag(resumeId, tag) {
  return request({
    url: '/resume/tag/remove',
    method: 'put',
    params: { resumeId, tag }
  })
}

export function searchResume(keyword) {
  return request({
    url: '/resume/search',
    method: 'get',
    params: { keyword }
  })
}

export function getResumeStats() {
  return request({
    url: '/resume/stats',
    method: 'get'
  })
}

export function getResumeTagList() {
  return request({
    url: '/resume-tag/list',
    method: 'get'
  })
}

export function createResumeTag(data) {
  return request({
    url: '/resume-tag',
    method: 'post',
    data
  })
}

export function updateResumeTag(data) {
  return request({
    url: '/resume-tag',
    method: 'put',
    data
  })
}

export function deleteResumeTag(id) {
  return request({
    url: `/resume-tag/${id}`,
    method: 'delete'
  })
}

export function getScreeningPage(params) {
  return request({
    url: '/screening/page',
    method: 'get',
    params
  })
}

export function getScreeningList() {
  return request({
    url: '/screening/list',
    method: 'get'
  })
}

export function getScreening(id) {
  return request({
    url: `/screening/${id}`,
    method: 'get'
  })
}

export function createScreening(data) {
  return request({
    url: '/screening',
    method: 'post',
    data
  })
}

export function updateScreening(data) {
  return request({
    url: '/screening',
    method: 'put',
    data
  })
}

export function updateHrEvaluation(id, data) {
  return request({
    url: `/screening/hr-evaluation/${id}`,
    method: 'put',
    data
  })
}

export function updateTechnicalEvaluation(id, data) {
  return request({
    url: `/screening/technical-evaluation/${id}`,
    method: 'put',
    data
  })
}

export function updateManagerEvaluation(id, data) {
  return request({
    url: `/screening/manager-evaluation/${id}`,
    method: 'put',
    data
  })
}

export function scheduleScreeningInterview(id, data) {
  return request({
    url: `/screening/schedule-interview/${id}`,
    method: 'put',
    data
  })
}

export function passScreening(id) {
  return request({
    url: `/screening/pass/${id}`,
    method: 'put'
  })
}

export function rejectScreening(id) {
  return request({
    url: `/screening/reject/${id}`,
    method: 'put'
  })
}

export function deleteScreening(id) {
  return request({
    url: `/screening/${id}`,
    method: 'delete'
  })
}

export function getScreeningStats() {
  return request({
    url: '/screening/stats',
    method: 'get'
  })
}

export function getInterviewPage(params) {
  return request({
    url: '/interview/page',
    method: 'get',
    params
  })
}

export function getInterviewList() {
  return request({
    url: '/interview/list',
    method: 'get'
  })
}

export function getInterview(id) {
  return request({
    url: `/interview/${id}`,
    method: 'get'
  })
}

export function createInterview(data) {
  return request({
    url: '/interview',
    method: 'post',
    data
  })
}

export function updateInterview(data) {
  return request({
    url: '/interview',
    method: 'put',
    data
  })
}

export function submitInterviewEvaluation(data) {
  return request({
    url: '/interview/evaluation',
    method: 'put',
    data
  })
}

export function passInterview(id) {
  return request({
    url: `/interview/pass/${id}`,
    method: 'put'
  })
}

export function failInterview(id) {
  return request({
    url: `/interview/fail/${id}`,
    method: 'put'
  })
}

export function scheduleNextInterviewRound(id, data) {
  return request({
    url: `/interview/next-round/${id}`,
    method: 'post',
    data
  })
}

export function deleteInterview(id) {
  return request({
    url: `/interview/${id}`,
    method: 'delete'
  })
}

export function getInterviewStats() {
  return request({
    url: '/interview/stats',
    method: 'get'
  })
}

export function getInterviewerList() {
  return request({
    url: '/interviewer/list',
    method: 'get'
  })
}

export function getAvailableInterviewers() {
  return request({
    url: '/interviewer/available',
    method: 'get'
  })
}

export function getInterviewer(id) {
  return request({
    url: `/interviewer/${id}`,
    method: 'get'
  })
}

export function createInterviewer(data) {
  return request({
    url: '/interviewer',
    method: 'post',
    data
  })
}

export function updateInterviewer(data) {
  return request({
    url: '/interviewer',
    method: 'put',
    data
  })
}

export function deleteInterviewer(id) {
  return request({
    url: `/interviewer/${id}`,
    method: 'delete'
  })
}

export function getOfferPage(params) {
  return request({
    url: '/offer/page',
    method: 'get',
    params
  })
}

export function getOfferList() {
  return request({
    url: '/offer/list',
    method: 'get'
  })
}

export function getOffer(id) {
  return request({
    url: `/offer/${id}`,
    method: 'get'
  })
}

export function createOffer(data) {
  return request({
    url: '/offer',
    method: 'post',
    data
  })
}

export function updateOffer(data) {
  return request({
    url: '/offer',
    method: 'put',
    data
  })
}

export function sendOffer(id) {
  return request({
    url: `/offer/send/${id}`,
    method: 'put'
  })
}

export function acceptOffer(id) {
  return request({
    url: `/offer/accept/${id}`,
    method: 'put'
  })
}

export function rejectOffer(id, reason) {
  return request({
    url: `/offer/reject/${id}`,
    method: 'put',
    params: { reason }
  })
}

export function archiveOffer(id) {
  return request({
    url: `/offer/archive/${id}`,
    method: 'put'
  })
}

export function deleteOffer(id) {
  return request({
    url: `/offer/${id}`,
    method: 'delete'
  })
}

export function getOfferStats() {
  return request({
    url: '/offer/stats',
    method: 'get'
  })
}

export function getOnboardingPage(params) {
  return request({
    url: '/onboarding/page',
    method: 'get',
    params
  })
}

export function getOnboardingList() {
  return request({
    url: '/onboarding/list',
    method: 'get'
  })
}

export function getOnboarding(id) {
  return request({
    url: `/onboarding/${id}`,
    method: 'get'
  })
}

export function createOnboarding(data) {
  return request({
    url: '/onboarding',
    method: 'post',
    data
  })
}

export function updateOnboarding(data) {
  return request({
    url: '/onboarding',
    method: 'put',
    data
  })
}

export function completeBackgroundCheck(id, report) {
  return request({
    url: `/onboarding/background-check/${id}`,
    method: 'put',
    params: { report }
  })
}

export function createSystemAccount(id, username, password) {
  return request({
    url: `/onboarding/create-account/${id}`,
    method: 'put',
    params: { username, password }
  })
}

export function completeOnboarding(id) {
  return request({
    url: `/onboarding/complete/${id}`,
    method: 'put'
  })
}

export function deleteOnboarding(id) {
  return request({
    url: `/onboarding/${id}`,
    method: 'delete'
  })
}

export function getOnboardingStats() {
  return request({
    url: '/onboarding/stats',
    method: 'get'
  })
}

export function getOnboardingMaterialList(onboardingId) {
  return request({
    url: `/onboarding-material/onboarding/${onboardingId}`,
    method: 'get'
  })
}

export function collectOnboardingMaterial(id) {
  return request({
    url: `/onboarding-material/collect/${id}`,
    method: 'put'
  })
}

export function getChannelConversionRate() {
  return request({
    url: '/report/channel-conversion',
    method: 'get'
  })
}

export function getPositionFillCycle() {
  return request({
    url: '/report/position-fill-cycle',
    method: 'get'
  })
}

export function getInterviewPassRate() {
  return request({
    url: '/report/interview-pass-rate',
    method: 'get'
  })
}

export function getRecruitmentOverview() {
  return request({
    url: '/report/overview',
    method: 'get'
  })
}

export function getMonthlyHireTrend() {
  return request({
    url: '/report/monthly-hire-trend',
    method: 'get'
  })
}

export function getDeptRecruitmentStats() {
  return request({
    url: '/report/dept-stats',
    method: 'get'
  })
}
