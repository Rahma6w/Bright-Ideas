const path = require('path');
const webpack = require('webpack');
const HtmlWebpackPlugin = require('html-webpack-plugin');
const MiniCssExtractPlugin = require('mini-css-extract-plugin');
const CopyWebpackPlugin = require('copy-webpack-plugin');

// Optional frontend-web/.env file (see .env.example). Real environment variables win.
try {
  process.loadEnvFile(path.resolve(__dirname, '.env'));
} catch {
  // No .env file: the defaults below are used.
}

module.exports = (env, argv) => {
  const isProduction = argv.mode === 'production';

  return {
    entry: './src/main.jsx',
    output: {
      path: path.resolve(__dirname, 'dist'),
      filename: isProduction ? 'js/[name].[contenthash:8].js' : 'js/[name].js',
      publicPath: '/',
      clean: true,
    },
    devtool: isProduction ? 'source-map' : 'eval-cheap-module-source-map',
    resolve: {
      extensions: ['.js', '.jsx'],
    },
    module: {
      rules: [
        {
          test: /\.jsx?$/,
          exclude: /node_modules/,
          use: 'babel-loader',
        },
        {
          test: /\.css$/,
          use: [
            isProduction ? MiniCssExtractPlugin.loader : 'style-loader',
            // url: false keeps "/assets/..." paths as they are; those files are served from public/.
            { loader: 'css-loader', options: { url: false } },
          ],
        },
      ],
    },
    plugins: [
      new HtmlWebpackPlugin({ template: './public/index.html' }),
      new webpack.DefinePlugin({
        'process.env.API_URL': JSON.stringify(process.env.API_URL || 'http://localhost:8080/api'),
        // Development shortcut for the staff dashboard (see src/config/devAdmin.js).
        'process.env.DEV_ADMIN_AUTO_LOGIN': JSON.stringify(
          process.env.DEV_ADMIN_AUTO_LOGIN || (isProduction ? 'false' : 'true'),
        ),
        'process.env.DEV_ADMIN_EMAIL': JSON.stringify(process.env.DEV_ADMIN_EMAIL || 'staff.admin@example.test'),
        'process.env.DEV_ADMIN_PASSWORD': JSON.stringify(process.env.DEV_ADMIN_PASSWORD || 'StaffAdmin2026'),
      }),
      isProduction &&
        new MiniCssExtractPlugin({ filename: 'css/[name].[contenthash:8].css' }),
      isProduction &&
        new CopyWebpackPlugin({
          patterns: [{ from: 'public/assets', to: 'assets' }],
        }),
    ].filter(Boolean),
    devServer: {
      static: { directory: path.resolve(__dirname, 'public') },
      // The backend only accepts calls from this port (CORS_ALLOWED_ORIGINS).
      port: 5173,
      open: true,
      hot: true,
    },
  };
};
