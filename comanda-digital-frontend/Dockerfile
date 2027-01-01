FROM node:24-slim AS build
WORKDIR /app
ENV NEXT_TELEMETRY_DISABLED=1
COPY package.json package-lock.json ./
RUN --mount=type=cache,target=/root/.npm npm ci
COPY . .
RUN mkdir -p public && NEXT_STANDALONE=1 npm run build

FROM node:24-slim
WORKDIR /app
ENV NODE_ENV=production NEXT_TELEMETRY_DISABLED=1 HOSTNAME=:: PORT=3100
COPY --from=build --chown=10001:10001 /app/.next/standalone ./
COPY --from=build --chown=10001:10001 /app/.next/static ./.next/static
COPY --from=build --chown=10001:10001 /app/public ./public
USER 10001:10001
EXPOSE 3100
HEALTHCHECK --interval=5s --timeout=4s --start-period=15s --retries=6 \
  CMD ["node","-e","fetch('http://127.0.0.1:'+(process.env.PORT||3100)+'/login',{redirect:'manual',signal:AbortSignal.timeout(3000)}).then(r=>process.exit(r.status===200?0:1),()=>process.exit(1))"]
CMD ["sh","-ec","export PORT=\"${PORT:-3100}\" HOSTNAME=::; exec node server.js"]
