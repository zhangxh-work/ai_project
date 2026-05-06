class AUTH {
  constructor() {
    this.token = null;
    this.authorization = "";
    this.checkToken();
  }

  // 检查并获取token
  checkToken() {
    // 从sessionStorage获取token
    this.token = window.sessionStorage["hdp-token"];

    // 从URL参数获取token
    const urlParams = this.getUrlParams();
    if (urlParams && urlParams.token) {
      this.token = urlParams.token;
      window.sessionStorage["hdp-token"] = this.token;
    }
    // 从currentUser获取token
    else if (
      !this.token &&
      window.sessionStorage &&
      window.sessionStorage.currentUser
    ) {
      try {
        this.token = JSON.parse(window.sessionStorage.currentUser).token;
      } catch (e) {
        console.error("解析currentUser失败:", e);
      }
    }

    // 构建authorization字符串
    if (this.token) {
      this.authorization = "Bearer " + this.token;
      this.addToken(); // 更新Swagger配置
      this.setupRequestHeaders(); // 自动添加请求头
    }
  }

  // 获取URL参数
  getUrlParams() {
    const params = {};
    const url = window.location.href;
    const paramStr = url.split("?")[1];
    if (paramStr) {
      const paramArr = paramStr.split("&");
      paramArr.forEach((item) => {
        const [key, value] = item.split("=");
        params[key] = decodeURIComponent(value);
      });
    }
    return params;
  }

  // 更新SwaggerBootstrapUi的安全配置
  addToken() {
    if (window.localStorage) {
      const storeKey = "SwaggerBootstrapUiSecuritys";
      const _securityValue = window.localStorage[storeKey];
      if (_securityValue) {
        try {
          const sbs = JSON.parse(_securityValue);
          for (let i = 0; i < sbs.length; i++) {
            const doc = sbs[i];
            if (doc.value) {
              for (let j = 0; j < doc.value.length; j++) {
                const val = doc.value[j];
                val.value = this.authorization;
                val.txtValue = this.authorization;
              }
            }
          }
          window.localStorage.setItem(storeKey, JSON.stringify(sbs));
        } catch (e) {
          console.error("更新Swagger配置失败:", e);
        }
      }
    }
  }

  // 自动添加请求头
  setupRequestHeaders() {
    const that = this;

    // 重写XMLHttpRequest的send方法
    if (window.XMLHttpRequest) {
      const originalSend = XMLHttpRequest.prototype.send;
      XMLHttpRequest.prototype.send = function (data) {
        if (!this.Authorization) {
          this.setRequestHeader("Authorization", that.authorization);
          this.Authorization = true;
        }
        return originalSend.apply(this, arguments);
      };
    }

    // 兼容jQuery的ajax请求
    if (window.jQuery) {
      $(document).ajaxSend(function (event, xhr) {
        if (!xhr.getRequestHeader("Authorization")) {
          xhr.setRequestHeader("Authorization", that.authorization);
        }
      });
    }
  }
}

// 初始化AUTH
new AUTH();
