import type { router } from "./main";

declare module "@kitbag/router" {
  interface Register {
    router: typeof router;
  }
}
