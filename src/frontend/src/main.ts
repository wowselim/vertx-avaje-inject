import { createApp } from "vue";
import "./style.css";
import App from "./App.vue";
import { createRoute } from "@kitbag/router";
import { createRouter } from "@kitbag/router";

import HomeView from "../src/components/Home.vue";
import AboutView from "../src/components/About.vue";

const routes = [
  createRoute({ name: "home", path: "/", component: HomeView }),
  createRoute({ name: "about", path: "/about", component: AboutView }),
] as const;

export const router = createRouter(routes);

const app = createApp(App);
app.use(router);
app.mount("#app");
