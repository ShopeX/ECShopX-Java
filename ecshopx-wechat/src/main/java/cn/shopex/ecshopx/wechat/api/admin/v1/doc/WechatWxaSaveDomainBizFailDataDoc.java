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
 * 仅 OpenAPI 文档；保存域名参数/微信失败 data（message + status_code 422，无 code 键；HTTP 仍 200；方法级 DINGO_422）。
 * 注意区分：「小程序未绑定，请重新绑定」（绑定校验）带 code=400001+status_code=400；「当前公众号或小程序未绑定或已解绑，请重新授权」（token 服务）同样 400001+400。
 */
@Schema(name = "WechatWxaSaveDomainBizFailData")
public class WechatWxaSaveDomainBizFailDataDoc {

	@Schema(description = "错误文案：登录上下文无效（JWT company_id 缺失/非数字）/ 微信开放平台组件配置不完整 / 微信开放平台 component_verify_ticket 未配置或未同步 / 小程序直连密钥未配置 / 微信 errorMsg 原文（token 获取 WxErrorException → ResourceException，缺省「微信接口调用失败」）/ 微信接口请求失败（域名调用非 WxError 异常）", example = "微信开放平台组件配置不完整")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
