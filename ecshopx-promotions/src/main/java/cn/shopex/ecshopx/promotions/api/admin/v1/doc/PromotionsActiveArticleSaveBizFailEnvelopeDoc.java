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
 * 仅 OpenAPI 文档；活动文章保存业务失败信封（HTTP 仍 200）：类级 DINGO_422 → {"data":{message,status_code:422}}。
 * 文案（MessageSource 本地化，缺省中文）：请求体不能为空 / 文章标题必填，且最大长度不超过200个汉字 /
 * 文章内容不能为空 / 封面不能为空 / 跳转链接不能为空 / 排序格式不正确（is_show/sort 非数字）/ 活动文章保存失败（INSERT ≠1 行）。
 */
@Schema(name = "PromotionsActiveArticleSaveBizFailEnvelope")
public class PromotionsActiveArticleSaveBizFailEnvelopeDoc {

	@Schema(description = "错误详情", example = "")
	public PromotionsActiveArticleSaveBizFailDataDoc data;

}
