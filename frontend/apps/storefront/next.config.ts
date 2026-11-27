import type { NextConfig } from "next";

const config: NextConfig = {
  output: "standalone",
  transpilePackages: ["@shop/ui", "@shop/api-client"],
  poweredByHeader: false,
};

export default config;
