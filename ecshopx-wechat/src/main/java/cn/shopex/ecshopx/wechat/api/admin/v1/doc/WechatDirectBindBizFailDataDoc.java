/**
 * Copyright 2019-2026 ShopeX
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */


package cn.shopex.ecshopx.wechat.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；直连绑定参数/业务失败 data（message + status_code 422，无 code 键；HTTP 仍 200）。{label}=小程序/公众号 随 bind_type。
 */
@Schema(name = "WechatDirectBindBizFailData")
public class WechatDirectBindBizFailDataDoc {

	@Schema(description = "错误文案：登录上下文无效 / 您传入的绑定小程序或者公众号类型有误！ / 请选择小程序模板 / 请输入{小程序|公众号}名称 / 请输入{小程序|公众号}appid / 请输入{小程序|公众号}appsecret / 历史绑定的小程序不是直连绑定，不能更换为直连 / 小程序已有用户授权信息，不可更换绑定 / 绑定失败，{label}已被占用（跨公司）/ {label}已经绑定过第三方授权，不能改为直连 / 更换直连{label}有误，新的{label}已存在 / 更换直连授权失败，原绑定不存在", example = "绑定失败，小程序已被占用")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
