// 请求响应参数（不包含data）
export interface Result {
  code: number;
  message: string;
}

// 请求响应参数（包含data）
export interface ResultData<T = any> extends Result {
  data: T;
}

// 分页响应参数
export interface ResPage<T> {
  records: T[];
  total: number;
  current: number;
  size: number;
}

// 分页请求参数
export interface ReqPage {
  page: number;
  size: number;
}

// 文件上传模块
export namespace Upload {
  export interface ResFileUrl {
    fileUrl: string;
  }
}

// 登录模块
export namespace Login {
  export interface ReqLoginForm {
    username: string;
    password: string;
  }
  export interface ResLogin {
    token: string;
    userInfo: {
      id: number;
      username: string;
      nickname: string;
      avatar: string;
      role: number;
      creditScore: number;
      status: number;
    };
  }
  export interface ResAuthButtons {
    [key: string]: string[];
  }
}
