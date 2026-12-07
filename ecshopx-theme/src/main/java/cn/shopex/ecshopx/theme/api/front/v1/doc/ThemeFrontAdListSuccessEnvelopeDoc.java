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

package cn.shopex.ecshopx.theme.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；广告列表成功信封（**标准 ApiResult，data 为数组**，theme front
 * PagesAdPlaceController.getAdList → PagesAdPlaceWxappAdListService.getAdList）。
 *
 * <p>筛选恒定：source_id IS NULL（平台广告）、audit_status=approved、start_time ≤ now ≤ end_time、
 * pages 精确等于 page_type、ad_type ∈ {popup, carousel}、regionauth_id 精确匹配。
 *
 * <p>传有效 distributor_id 时**追加一批 use_bound=1 且绑定该门店的广告**，与 use_bound=0 批次合并后按 (sort, id) 倒序。
 *
 * <p>标签过滤：匿名剔除所有带标签广告；登录会员仅保留命中标签（related=true）的广告，无标签广告始终保留。
 *
 * <p>副作用：无（只读 SELECT；会员标签判定走 MemberTagsCheckAndProcessService）。
 */
@Schema(
		name = "ThemeFrontAdListSuccessEnvelope",
		description = "广告列表成功信封（标准 ApiResult；data 为广告行数组，行恒 25 键）")
public class ThemeFrontAdListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "广告行数组（无命中 → []）")
	@ArraySchema(
			arraySchema = @Schema(description = "广告行（(sort,id) 倒序）"),
			schema = @Schema(implementation = ThemeFrontAdListRowDoc.class))
	public List<ThemeFrontAdListRowDoc> data;
}
