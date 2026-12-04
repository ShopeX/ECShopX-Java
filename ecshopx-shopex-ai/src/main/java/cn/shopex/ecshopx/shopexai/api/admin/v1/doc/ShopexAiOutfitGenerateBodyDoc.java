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


package cn.shopex.ecshopx.shopexai.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；穿搭生成请求体（**真实 @RequestBody @Valid GenerateOutfitRequest DTO，camelCase 键**）。
 * Bean Validation：memberId/itemId/modelId @NotNull、topGarmentUrl @NotBlank；违反 → **真实 HTTP 422**
 * ApiResult {code:422,msg:"{field}: {message}"（多字段分号拼接；如「memberId: 不能为null」）。
 * body 缺失/非法 JSON → 真实 HTTP 400 {code:400,msg:"请求体格式错误"}。
 * **控制器硬编码 companyId=1/operatorId=1/distributorId=0（不取 JWT，实现如此）**。
 */
@Schema(name = "ShopexAiOutfitGenerateBody")
public class ShopexAiOutfitGenerateBodyDoc {

	@Schema(description = "会员ID（@NotNull；缺失 → 422 校验失败）", example = "2001",
			requiredMode = Schema.RequiredMode.REQUIRED)
	public Integer memberId;

	@Schema(description = "商品ID（@NotNull）", example = "3001",
			requiredMode = Schema.RequiredMode.REQUIRED)
	public Integer itemId;

	@Schema(description = "模特ID（@NotNull；member_outfit 表 selectById **不带公司过滤**；不存在 → 真实 400「穿搭模型不存在」；模特图为空 → 真实 400「模特图地址无效」）", example = "1",
			requiredMode = Schema.RequiredMode.REQUIRED)
	public Long modelId;

	@Schema(description = "上装图 URL（@NotBlank；空白 → 422 校验失败）", example = "https://cdn.example.com/top.jpg",
			requiredMode = Schema.RequiredMode.REQUIRED)
	public String topGarmentUrl;

	@Schema(description = "下装图 URL（可选；null 时任务/远端请求按空串处理）", example = "https://cdn.example.com/bottom.jpg")
	public String bottomGarmentUrl;
}
