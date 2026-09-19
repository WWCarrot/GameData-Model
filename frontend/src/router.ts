import { createRouter, createWebHashHistory } from 'vue-router'

export default createRouter({
  history: createWebHashHistory(),
  routes: [
    { path: '/', component: () => import('./pages/DashboardPage.vue') },
    { path: '/library', component: () => import('./pages/LibraryPage.vue') },
    { path: '/recommendations', component: () => import('./pages/RecommendationsPage.vue') },
    { path: '/advisor', component: () => import('./pages/AdvisorPage.vue') },
    { path: '/account', component: () => import('./pages/AccountPage.vue') },
    { path: '/admin', component: () => import('./pages/AdminPage.vue') },
  ],
  scrollBehavior: () => ({ top: 0 }),
})
