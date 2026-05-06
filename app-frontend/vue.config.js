module.exports = {
  devServer: {
    proxy: {
      "/api": {
        target: "http://localhost:8090",
        changeOrigin: true,
      },
    },
    historyApiFallback: true,
  },
};
