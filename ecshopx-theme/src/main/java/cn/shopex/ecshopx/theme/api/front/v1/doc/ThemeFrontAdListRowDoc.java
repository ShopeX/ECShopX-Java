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
 * 仅 OpenAPI 文档；C 端广告列表行（PagesAdPlaceListService.listUnpagedMapsWithRelForWxapp，
 * **恒 25 键** = 列映射 21 键 + ad_place_id + distributor_id + rel_tags + rel_distributors；
 * **includeDerivedStatus=false，故不含派生 status 键**）。
 *
 * <p>ad_place_id / distributor_id 来自门店关联 JOIN：**只有传了有效 distributor_id 且命中 use_bound=1 的那批行才有值，
 * 其余恒 null**。
 *
 * <p>排序：单批为 SQL 的 sort DESC, id DESC；传门店时两批合并后按 (sort, id) 整体倒序。
 */
@Schema(name = "ThemeFrontAdListRow", description = "C 端广告列表行（恒 25 键）")
public class ThemeFrontAdListRowDoc {

	@Schema(description = "广告位 ID", example = "501")
	public Long id;

	@Schema(description = "公司 ID", example = "38")
	public Long company_id;

	@Schema(description = "区域 ID（null 归一 0）", example = "0")
	public Long regionauth_id;

	@Schema(description = "适用范围（0=全部 1=指定店铺）", example = "0")
	public Integer use_bound;

	@Schema(description = "广告类型（本端点只会是 popup 或 carousel）", example = "carousel")
	public String ad_type;

	@Schema(description = "广告位名称", example = "首页轮播")
	public String name;

	@Schema(description = "关联页面（与 page_type 精确相等）", example = "index")
	public String pages;

	@Schema(description = "开始时间（Unix 秒；≤ now）", example = "1764892800")
	public Long start_time;

	@Schema(description = "结束时间（Unix 秒；≥ now）", example = "1767484800")
	public Long end_time;

	@Schema(description = "创建时间（Unix 秒）", example = "1764892800")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒；可 null）", example = "1764892800")
	public Integer updated;

	@Schema(
			description = "广告设置（**DB JSON 字符串原值，本端点不解码**）",
			example = "[{\"image\":\"https://cdn.example.com/ad/1.jpg\",\"link\":\"/goods/3001\"}]")
	public String setting;

	@Schema(description = "自动播放（0/1，缺省 0）", example = "1")
	public Integer auto_play;

	@Schema(description = "播放间隔（秒，缺省 3）", example = "3")
	public Integer play_interval;

	@Schema(description = "自动关闭（0/1，缺省 0）", example = "0")
	public Integer auto_close;

	@Schema(description = "关闭延迟（秒，缺省 10）", example = "10")
	public Integer close_delay;

	@Schema(description = "添加者 ID（本端点只查 source_id IS NULL 的平台广告，故恒 null）", example = "0", nullable = true)
	public Long source_id;

	@Schema(description = "审核状态（**本端点恒 approved**）", example = "approved")
	public String audit_status;

	@Schema(description = "审核备注（可 null）", example = "")
	public String audit_remark;

	@Schema(description = "排序（倒序主键）", example = "10")
	public Integer sort;

	@Schema(description = "埋点上报参数（可 null）", example = "")
	public String tracking_code;

	@Schema(
			description = "门店关联表的广告位 ID（**未传有效 distributor_id 或该行来自 use_bound=0 批次时恒 null**）",
			example = "501",
			nullable = true)
	public Long ad_place_id;

	@Schema(
			description = "门店关联表的门店 ID（**同上，未命中门店批次时恒 null**）",
			example = "12",
			nullable = true)
	public Long distributor_id;

	@Schema(description = "关联会员标签（无 → []；**匿名请求下有标签的广告会被整体剔除**）")
	@ArraySchema(
			arraySchema = @Schema(description = "标签数组"),
			schema = @Schema(implementation = ThemeFrontAdListRelTagDoc.class))
	public List<ThemeFrontAdListRelTagDoc> rel_tags;

	@Schema(description = "关联门店（无 → []）")
	@ArraySchema(
			arraySchema = @Schema(description = "门店数组"),
			schema = @Schema(implementation = ThemeFrontAdListRelDistributorDoc.class))
	public List<ThemeFrontAdListRelDistributorDoc> rel_distributors;
}
