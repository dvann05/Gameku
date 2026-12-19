module.exports = {
  apps: [
    {
      name: 'lembahagung-mp',
      script: 'src/index.js',
      cwd: '/opt/lembahagung-server',
      instances: 1,
      exec_mode: 'fork',
      autorestart: true,
      watch: false,
      max_memory_restart: '512M',
      env: {
        NODE_ENV: 'production',
      },
      out_file: '/opt/lembahagung-server/logs/out.log',
      error_file: '/opt/lembahagung-server/logs/error.log',
      log_date_format: 'YYYY-MM-DD HH:mm:ss Z',
    },
  ],
};
