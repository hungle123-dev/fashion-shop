# syntax=docker/dockerfile:1
# Dùng chung cho storefront và admin: docker build --build-arg APP=storefront|admin
FROM node:22-alpine AS base
ENV PNPM_HOME=/pnpm PATH=/pnpm:$PATH NEXT_TELEMETRY_DISABLED=1
RUN corepack enable

FROM base AS build
ARG APP
WORKDIR /repo
COPY . .
RUN --mount=type=cache,id=pnpm,target=/pnpm/store pnpm install --frozen-lockfile
# Không gọi API lúc build (SRS-FE-25): trang dùng connection() nên render lúc có request
RUN pnpm --filter ${APP} build
# App chưa có public/ (admin) vẫn COPY được ở bước sau
RUN mkdir -p apps/${APP}/public

FROM base AS run
ARG APP
ENV NODE_ENV=production HOSTNAME=0.0.0.0
WORKDIR /app
RUN addgroup -S app && adduser -S app -G app
COPY --from=build --chown=app:app /repo/apps/${APP}/.next/standalone ./
COPY --from=build --chown=app:app /repo/apps/${APP}/.next/static ./apps/${APP}/.next/static
# standalone không gồm public/ (ảnh mẫu public/sample/, FS-13b), phải chép riêng
COPY --from=build --chown=app:app /repo/apps/${APP}/public ./apps/${APP}/public
USER app
ENV APP_DIR=apps/${APP}
CMD ["sh", "-c", "node ${APP_DIR}/server.js"]
