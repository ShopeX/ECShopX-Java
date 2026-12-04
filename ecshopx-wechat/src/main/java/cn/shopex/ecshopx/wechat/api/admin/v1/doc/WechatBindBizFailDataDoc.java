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
 * 仅 OpenAPI 文档；回调绑定授权参数/业务失败 data（message + status_code 422，无 code 键；HTTP 仍 200）。
 */
@Schema(name = "WechatBindBizFailData")
public class WechatBindBizFailDataDoc {

	@Schema(description = "错误文案：登录上下文无效（JWT company_id/operator_id 缺失或非数字）/ 授权数据无效（auth_code 换取失败/appid 空/authorizer_info 非对象）/ 当前公众号已绑定其他账号，请解绑后在绑定（原文含错字）/ 只支持服务号或小程序授权 / 请授权公众号账号（auth_type=woa 但小程序）/ 请授权小程序账号（auth_type=wxa 但公众号）/ 不支持个人账号授权，请使用企业账号 / 当前账号未认证，不支持绑定（verify id=-1）", example = "只支持服务号或小程序授权")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
