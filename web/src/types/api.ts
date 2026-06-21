export interface ApiResponse<T>{code:string;message:string;data:T;traceId:string;timestamp:string}
export interface TokenResponse{accessToken:string;refreshToken:string;expiresIn:number;tokenType:string}
export interface Me{ id:string;username:string;displayName:string;memberId?:string;roles:string[];permissions:string[];memberDataScopes:string[] }

