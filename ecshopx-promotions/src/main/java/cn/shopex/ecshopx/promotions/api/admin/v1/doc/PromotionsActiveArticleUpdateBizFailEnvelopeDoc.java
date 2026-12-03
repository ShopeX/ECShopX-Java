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


package cn.shopex.ecshopx.promotions.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；活动文章更新业务失败信封（HTTP 仍 200）：类级 DINGO_422 → {"data":{message,status_code:422}}。
 * 文案（MessageSource 本地化）：请求体不能为空 / 请选择文章（id 宽松解析为 0）/ 文章标题必填，且最大长度不超过200个汉字 /
 * 文章内容不能为空 / 封面不能为空 / 跳转链接不能为空 / 排序格式不正确。**更新 0 行不报错（success=false）**。
 */
@Schema(name = "PromotionsActiveArticleUpdateBizFailEnvelope", description = "参数失败（HTTP 200，data.status_code=422）")
public class PromotionsActiveArticleUpdateBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public PromotionsActiveArticleUpdateBizFailDataDoc data;

	@Schema(name = "PromotionsActiveArticleUpdateBizFailData")
	public static class PromotionsActiveArticleUpdateBizFailDataDoc {

		@Schema(description = "错误文案（见类 javadoc，随请求语言本地化）", example = "请选择文章")
		public String message;

		@Schema(description = "嵌入状态码，固定 422", example = "422")
		public Integer status_code;
	}
}
