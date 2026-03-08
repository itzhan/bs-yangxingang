import { Login } from "@/api/interface/index";
import authMenuList from "@/assets/json/authMenuList.json";
import authButtonList from "@/assets/json/authButtonList.json";
import http from "@/api";

/**
 * @name 登录模块
 */
// 用户登录
export const loginApi = (params: Login.ReqLoginForm) => {
  return http.post<Login.ResLogin>(`/auth/login`, params, { loading: false });
};

// 获取菜单列表 — 使用本地 JSON 配置
export const getAuthMenuListApi = () => {
  // 直接返回本地菜单数据
  return authMenuList;
};

// 获取按钮权限 — 使用本地 JSON 配置
export const getAuthButtonListApi = () => {
  return authButtonList;
};

// 用户退出登录（前端清 token 即可，后端无 logout 接口）
export const logoutApi = () => {
  return Promise.resolve();
};
