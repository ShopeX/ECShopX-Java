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
 * 仅 OpenAPI 文档；广告位列表行（toColumnNamesData 21 键 + 派生 status + rel_tags + rel_distributors，**恒 24 键**）。
 * status 派生：now<start_time → 0 未开始；now>end_time → 2 已结束；否则 1 进行中（null 时间按 0）。
 */
@Schema(name = "ThemeAdPlaceListRow")
public class ThemeAdPlaceListRowDoc {

	@Schema(description = "广告位ID", example = "101")
	public Long id;

	@Schema(description = "公司ID", example = "1")
	public Long company_id;

	@Schema(description = "区域授权ID（null → 0）", example = "0")
	public Long regionauth_id;

	@Schema(description = "是否限定店铺（0/1）", example = "1")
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

	@Schema(description = "更新时间（Unix 秒）", example = "1764892800")
	public Integer updated;

	@Schema(description = "广告设置（JSON 字符串原值）", example = "[{\"image\":\"https://cdn.example.com/ad/1.jpg\",\"link\":\"/goods/3001\"}]")
	public String setting;

	@Schema(description = "自动播放（0/1）", example = "1")
	public Integer auto_play;

	@Schema(description = "播放间隔（秒）", example = "3")
	public Integer play_interval;

	@Schema(description = "自动关闭（0/1）", example = "0")
	public Integer auto_close;

	@Schema(description = "关闭延时（秒）", example = "10")
	public Integer close_delay;

	@Schema(description = "来源店铺ID（distributor 创建=店铺ID；平台创建 0）", example = "0")
	public Long source_id;

	@Schema(description = "审核状态（submitting/processing/approved/rejected）", example = "approved")
	public String audit_status;

	@Schema(description = "审核备注")
	public String audit_remark;

	@Schema(description = "排序", example = "0")
	public Integer sort;

	@Schema(description = "统计代码")
	public String tracking_code;

	@Schema(description = "投放状态（派生：0 未开始/1 进行中/2 已结束）", example = "1")
	public Integer status;

	@Schema(description = "适用人群标签数组（无关联 []）")
	public java.util.List<ThemeAdPlaceListRelTagDoc> rel_tags;

	@Schema(description = "关联店铺数组（无关联 []）")
	public java.util.List<ThemeAdPlaceListRelDistributorDoc> rel_distributors;
}
