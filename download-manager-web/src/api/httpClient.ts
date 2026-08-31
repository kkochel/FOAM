import axios from "axios";
import {AppSettings} from "./AppSettings.ts";

export const axiosClient = axios.create({
    withCredentials: true,
    baseURL: AppSettings.DOMAIN,
    timeout: 4000,
    headers: {
        "Accept": "application/json",
        "Content-Type": "application/json; charset=utf-8",
    },
})

const refreshAccessToken = () => {
    return axiosClient.post("/api/auth/refresh-token", {});
}

axiosClient.interceptors.response.use(async (response) => {
    return response
}, function (error) {
    const originalConfig = error.config;
    const status = error?.response?.status;

    if (status === 412) {
        return refreshAccessToken()
            .then(() => originalConfig ? axiosClient(originalConfig) : Promise.reject(error))
            .catch(() => Promise.reject(error));
    }

    if (status === 403) {
        window.location.href = '/sign-in';
    }

    return Promise.reject(error);
})
