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
 * 仅 OpenAPI 文档；仅上传代码参数/业务失败 data（message + status_code，无 code 键；HTTP 仍 200）。嵌入 422/400 多态。
 */
@Schema(name = "WechatWxaOnlycodeBizFailData")
public class WechatWxaOnlycodeBizFailDataDoc {

	@Schema(description = "错误文案：登录上下文无效（JWT company_id/operator_id 缺失或非数字）/ 未配置小程序 AppId 且开放平台已关闭，无法完成域名修改与代码提交（wxaAppId 空白且 openThird=false，嵌入 400）/ 模板参数格式错误 / 选择的小程序模板不存在 / 小程序模板不存在 / 授权小程序已绑定其他模版，请换一个重试（400）/ 当前小程序未绑定开放平台，请到微信->开放平台开通（400）/ 域名配置失败/{异常message}（400）/ 参数序列化失败", example = "授权小程序已绑定其他模版，请换一个重试")
	public String message;

	@Schema(description = "嵌入状态码（422 缺省；部分分支 400；HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
