const target = process.env.MUSICSTORE_API_TARGET || 'http://127.0.0.1:8080';

module.exports = {
  '/api/**': { target },
  '/v3/api-docs': { target },
  '/v3/api-docs/**': { target },
  '/swagger-ui.html': { target },
  '/swagger-ui/**': { target },
};
