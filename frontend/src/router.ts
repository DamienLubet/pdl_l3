import { createWebHistory, createRouter } from "vue-router";
import { RouteRecordRaw } from "vue-router";

const routes: Array<RouteRecordRaw> = [
  {
    path: "/",
    name: "home",
    component: () => import("./components/Home.vue"),
    props: true,
  },
  {
    path: "/image/:id",
    name: "image",
    component: () => import("./components/Image.vue"),
    props: ({ params }) => ({ id: Number(params.id) || 0 }),
  },
  {
    path: "/options/:id",
    name: "options",
    component: () => import("./components/ImageOptions.vue"),
    props: ({ params }) => ({ id: Number(params.id) || 0 }),
  },
  {
    path: "/profile/:user",
    name: "profile",
    component: () => import("./components/Profile.vue"),
    props: ({ params }) => ({ user: params.user || '' }),
  },
  {
    path: "/upload",
    name: "upload",
    component: () => import("./components/Upload.vue"),
    props: true,
  },
  {
    path: "/users",
    name: "users",
    component: () => import("./components/User.vue"),
    props: true,
  },
  {
    path: "/carousel",
    name: "carousel",
    component: () => import("./components/Carousel.vue"),
    props: true,
  },
  {
    path: "/gallery",
    name: "gallery",
    component: () => import("./components/Gallery.vue"),
    props: true,
  },
];

const router = createRouter({
  history: createWebHistory(),
  routes,
});

export default router;