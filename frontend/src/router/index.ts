import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    component: () => import('../layouts/MainLayout.vue'),
    children: [
      { path: '', name: 'Home', component: () => import('../views/Home.vue') },
      { path: 'items', name: 'Items', component: () => import('../views/Items.vue') },
      { path: 'items/:id', name: 'ItemDetail', component: () => import('../views/ItemDetail.vue') },
      { path: 'publish', name: 'Publish', component: () => import('../views/Publish.vue'), meta: { auth: true } },
      { path: 'my/items', name: 'MyItems', component: () => import('../views/MyItems.vue'), meta: { auth: true } },
      { path: 'my/orders', name: 'MyOrders', component: () => import('../views/MyOrders.vue'), meta: { auth: true } },
      { path: 'my/favorites', name: 'MyFavorites', component: () => import('../views/MyFavorites.vue'), meta: { auth: true } },
      { path: 'profile', name: 'Profile', component: () => import('../views/Profile.vue'), meta: { auth: true } },
      { path: 'announcements', name: 'Announcements', component: () => import('../views/Announcements.vue') },
    ]
  },
  { path: '/login', name: 'Login', component: () => import('../views/Login.vue') },
  { path: '/register', name: 'Register', component: () => import('../views/Register.vue') },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

router.beforeEach((to, _from, next) => {
  const token = localStorage.getItem('token')
  if (to.meta.auth && !token) {
    next({ name: 'Login', query: { redirect: to.fullPath } })
  } else {
    next()
  }
})

export default router
