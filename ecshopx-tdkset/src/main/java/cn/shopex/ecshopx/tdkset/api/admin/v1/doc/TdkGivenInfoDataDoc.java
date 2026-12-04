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


package cn.shopex.ecshopx.tdkset.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；TDK 特定页面配置 data（TdkGivenSaveService.getGivenSetInfo）。
 * 数据源 **Redis 键 TdkGiven_{type}_{company_id}**（保存端写入 {语言标签:{title,mate_description,mate_keywords,update_time}}）；
 * 按 country_code（缺省 zh-CN）取语言切片；键缺失/非法 JSON/语言切片缺失或空 → **默认三键空串（无 update_time）**。
 * 命中切片整体透传（保存端恒 4 键）。
 */
@Schema(name = "TdkGivenInfoData")
public class TdkGivenInfoDataDoc {

	@Schema(description = "页面标题（默认空串）", example = "商品详情页")
	public String title;

	@Schema(description = "meta description（默认空串）", example = "精选好物")
	public String mate_description;

	@Schema(description = "meta keywords（默认空串；保存时中文逗号已转英文）", example = "好物,精选")
	public String mate_keywords;

	@Schema(description = "更新时间（Unix 秒；**条件键**：保存过的切片才有；默认形态缺失）", example = "1764892800")
	public Integer update_time;
}
