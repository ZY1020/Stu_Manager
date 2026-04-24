import http from './http';

export const authApi = {
  login(payload) {
    return http.post('/auth/login', payload);
  },
  profile() {
    return http.get('/auth/profile');
  },
  logout() {
    return http.post('/auth/logout');
  },
};

export const dashboardApi = {
  overview() {
    return http.get('/dashboard/overview');
  },
};

export const studentApi = {
  list(params) {
    return http.get('/student/list', { params });
  },
  add(payload) {
    return http.post('/student/add', payload);
  },
  update(id, payload) {
    return http.put(`/student/${id}`, payload);
  },
  remove(id) {
    return http.delete(`/student/${id}`);
  },
};

export const academicApi = {
  classes() {
    return http.get('/classes');
  },
  teachers() {
    return http.get('/teachers');
  },
  courses() {
    return http.get('/courses');
  },
  studentOptions() {
    return http.get('/students/options');
  },
  scores(params) {
    return http.get('/scores', { params });
  },
  scoreStatistics() {
    return http.get('/scores/statistics');
  },
  addScore(payload) {
    return http.post('/scores', payload);
  },
  updateScore(id, payload) {
    return http.put(`/scores/${id}`, payload);
  },
};
