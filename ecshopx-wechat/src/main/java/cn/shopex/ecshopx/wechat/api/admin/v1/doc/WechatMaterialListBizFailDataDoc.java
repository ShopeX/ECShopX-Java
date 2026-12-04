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
 * 仅 OpenAPI 文档；永久素材列表参数失败 data（message + status_code 422，无 code 键；HTTP 仍 200）。
 * 分页校验携带 fieldErrors（validation.required/integer/min.numeric/max.numeric），**DINGO 渲染不输出 fieldErrors**。
 */
@Schema(name = "WechatMaterialListBizFailData")
public class WechatMaterialListBizFailDataDoc {

	@Schema(description = "错误文案：获取微信图片列表出错.（page/pageSize 缺失/非整数/<1，pageSize>50；原文含句号）/ 当前账号未绑定公众号，请先绑定公众号", example = "获取微信图片列表出错.")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
