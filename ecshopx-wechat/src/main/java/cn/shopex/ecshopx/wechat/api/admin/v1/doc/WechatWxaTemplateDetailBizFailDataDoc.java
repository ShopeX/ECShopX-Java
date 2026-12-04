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
 * 仅 OpenAPI 文档；小程序模板详情参数/业务失败 data（message + status_code 422，无 code 键；HTTP 仍 200）。
 */
@Schema(name = "WechatWxaTemplateDetailBizFailData")
public class WechatWxaTemplateDetailBizFailDataDoc {

	@Schema(description = "错误文案：登录上下文无效（JWT company_id 缺失/非数字）/ 小程序模板不存在或已禁用（template_id 前导数字解析后无启用行；query 缺省 → null 查询）/ 授权数据不一致（weapp 行 appid 空或授权行缺失）", example = "小程序模板不存在或已禁用")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
