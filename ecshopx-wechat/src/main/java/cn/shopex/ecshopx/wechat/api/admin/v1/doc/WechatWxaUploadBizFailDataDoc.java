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
 * 仅 OpenAPI 文档；上架小程序审核参数/业务失败 data（message + status_code，无 code 键；HTTP 仍 200）。嵌入码多态（422 缺省/400）。
 */
@Schema(name = "WechatWxaUploadBizFailData")
public class WechatWxaUploadBizFailDataDoc {

	@Schema(description = "错误文案：登录上下文无效（JWT company_id/operator_id 缺失或非数字）/ 模板参数格式错误（query templateOptions 或非 Map/List）/ 选择的小程序模板不存在 / 小程序模板不存在 / 授权小程序已绑定其他模版，请换一个重试（400）/ 当前小程序未绑定开放平台，请到微信->开放平台开通（400）/ 请在微信小程序中设置服务类目 / 提交审核被中断 / 微信审核提交失败/{微信errmsg}（400）/ 域名配置失败/{异常message}（400）/ 参数序列化失败", example = "选择的小程序模板不存在")
	public String message;

	@Schema(description = "嵌入状态码（422 缺省；部分分支 400；HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
