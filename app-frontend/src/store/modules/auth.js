import axios from "../../api/axios";

const state = {
  isLoggedIn: !!localStorage.getItem("token"), // 根据 token 是否存在来初始化
  user: null,
  token: localStorage.getItem("token") || null,
};

const getters = {
  isLoggedIn: (state) => state.isLoggedIn,
  user: (state) => state.user,
  token: (state) => state.token,
};

const mutations = {
  SET_LOGGED_IN: (state, value) => {
    state.isLoggedIn = value;
  },
  SET_USER: (state, user) => {
    state.user = user;
  },
  SET_TOKEN: (state, token) => {
    state.token = token;
  },
};

const actions = {
  async login({ commit }, credentials) {
    try {
      const response = await axios.post("/auth/login", credentials);
      if (response.data && response.data.code === 200) {
        const token = response.data.data;
        localStorage.setItem("token", token);
        commit("SET_TOKEN", token);
        commit("SET_LOGGED_IN", true);
        // Get user profile
        const userResponse = await axios.get("/user/profile");
        if (userResponse.data && userResponse.data.code === 200) {
          commit("SET_USER", userResponse.data.data);
          return userResponse.data.data;
        } else {
          throw new Error(userResponse.data.message || "获取用户信息失败");
        }
      } else {
        throw new Error(response.data.message || "登录失败");
      }
    } catch (error) {
      console.error("Login error:", error);
      throw error;
    }
  },

  async register(_, userData) {
    try {
      const response = await axios.post("/auth/register", userData);
      if (response.data && response.data.code === 200) {
        return response.data.data;
      } else {
        throw new Error(response.data.message || "注册失败");
      }
    } catch (error) {
      console.error("Register error:", error);
      throw error;
    }
  },

  async logout({ commit }) {
    try {
      const response = await axios.post("/auth/logout");
      if (response.data && response.data.code === 200) {
        localStorage.removeItem("token");
        commit("SET_TOKEN", null);
        commit("SET_LOGGED_IN", false);
        commit("SET_USER", null);
      } else {
        throw new Error(response.data.message || "登出失败");
      }
    } catch (error) {
      console.error("Logout error:", error);
      // Even if logout fails, clear local storage
      localStorage.removeItem("token");
      commit("SET_TOKEN", null);
      commit("SET_LOGGED_IN", false);
      commit("SET_USER", null);
    }
  },
  async checkAuth({ commit, state }) {
    if (state.token) {
      try {
        const response = await axios.get("/user/profile");
        if (response.data && response.data.code === 200) {
          commit("SET_USER", response.data.data);
          commit("SET_LOGGED_IN", true);
          return response.data.data;
        } else {
          throw new Error(response.data.message || "获取用户信息失败");
        }
      } catch (error) {
        console.error("Auth check error:", error);
        localStorage.removeItem("token");
        commit("SET_TOKEN", null);
        commit("SET_LOGGED_IN", false);
        commit("SET_USER", null);
        return null;
      }
    }
    return null;
  },
};

export default {
  namespaced: true,
  state,
  getters,
  mutations,
  actions,
};
