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


package cn.shopex.ecshopx.theme.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；广告位行（PagesAdPlaceColumnNamesDataMapper.toColumnNamesData，**恒 21 键**；创建/更新/详情共用）。
 */
@Schema(name = "ThemeAdPlaceRow")
public class ThemeAdPlaceRowDoc {

	@Schema(description = "广告位ID", example = "101")
	public Long id;

	@Schema(description = "公司ID", example = "1")
	public Long company_id;

	@Schema(description = "区域授权ID（null → 0）", example = "0")
	public Long regionauth_id;

	@Schema(description = "是否限定店铺（有关联店铺 1，否则 0）", example = "1")
	public Integer use_bound;

	@Schema(description = "广告类型（popup/carousel）", example = "carousel")
	public String ad_type;

	@Schema(description = "广告名称", example = "首页轮播")
	public String name;

	@Schema(description = "应用页面", example = "index,goods")
	public String pages;

	@Schema(description = "开始时间（Unix 秒）", example = "1765000000")
	public Long start_time;

	@Schema(description = "结束时间（Unix 秒）", example = "1765600000")
	public Long end_time;

	@Schema(description = "创建时间（Unix 秒）", example = "1764892800")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒，=created）", example = "1764892800")
	public Integer updated;

	@Schema(description = "广告设置（JSON 字符串原值；未传 null）", example = "[{\"image\":\"https://cdn.example.com/ad/1.jpg\",\"link\":\"/goods/3001\"}]")
	public String setting;

	@Schema(description = "自动播放（默认 0）", example = "1")
	public Integer auto_play;

	@Schema(description = "播放间隔（默认 3）", example = "3")
	public Integer play_interval;

	@Schema(description = "自动关闭（默认 0）", example = "0")
	public Integer auto_close;

	@Schema(description = "关闭延时（默认 10）", example = "10")
	public Integer close_delay;

	@Schema(description = "来源店铺ID（distributor 操作员=店铺ID；否则 0）", example = "0")
	public Long source_id;

	@Schema(description = "审核状态（**创建恒 submitting**）", example = "submitting")
	public String audit_status;

	@Schema(description = "审核备注（**创建恒 null**（请求值不落库））")
	public String audit_remark;

	@Schema(description = "排序（默认 0）", example = "0")
	public Integer sort;

	@Schema(description = "统计代码（未传 null）")
	public String tracking_code;
}
