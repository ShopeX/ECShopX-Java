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
 * 仅 OpenAPI 文档；广告位创建请求体（**类型化 @Valid @FlexibleBody CreatePagesAdPlaceRequest DTO，16 键**，未知键忽略）。
 * 校验失败 → **真实 HTTP 422**「{字段}: {消息}」；Long 字段非法/body 非法 JSON → 真实 400「请求体格式错误」。
 * company_id 取 Operator JWT；**operator_type=distributor 时 source_id=店铺ID、关联仅该店铺；否则 source_id=0**。
 * 新建 audit_status 恒 submitting（待审核）。
 */
@Schema(name = "ThemeAdPlaceCreateBody")
public class ThemeAdPlaceCreateBodyDoc {

	@Schema(description = "广告类型（@NotBlank「广告类型必填」+ 仅 popup|carousel「广告类型必须是 popup 或 carousel」；**同一方法服务 /adplace/popup 与 /adplace/carousel 两路径，类型由 body 决定**）", requiredMode = Schema.RequiredMode.REQUIRED, example = "carousel")
	public String ad_type;

	@Schema(description = "广告名称（@NotBlank「广告名称必填」）", requiredMode = Schema.RequiredMode.REQUIRED, example = "首页轮播")
	public String name;

	@Schema(description = "开始时间（Unix 秒；@NotNull「开始时间必填」；数字或数字字符串（LenientLong），非法 → 真实 400「请求体格式错误」）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1765000000")
	public Long start_time;

	@Schema(description = "结束时间（Unix 秒；@NotNull zh_CN 文案为「结束时间比天」（**原文 typo，实现如此**）；解析同 start_time；不校验先后）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1765600000")
	public Long end_time;

	@Schema(description = "应用页面（@NotBlank「应用页面必填」；字符串原值，如页面标识逗号串）", requiredMode = Schema.RequiredMode.REQUIRED, example = "index,goods")
	public String pages;

	@Schema(description = "适用人群标签数组（可选；元素 tag_id @NotNull；逐条 INSERT rel_member_tags）")
	public java.util.List<ThemeAdPlaceRelTagDoc> rel_tags;

	@Schema(description = "区域授权ID（可选；缺省实体默认 0）")
	public Long regionauth_id;

	@Schema(description = "店铺ID数组（可选；**operator_type=distributor 时仅取首个元素**（首元素 null → 422「店铺 id 无效」），且 query distributor_id 优先；非 distributor 时全量；剔除 null/0 后逐条 INSERT rel_distributors，非空则 use_bound=1）")
	public java.util.List<Long> distributor_id;

	@Schema(description = "广告设置（JSON 字符串原值，如图片/链接配置）", example = "[{\"image\":\"https://cdn.example.com/ad/1.jpg\",\"link\":\"/goods/3001\"}]")
	public String setting;

	@Schema(description = "自动播放（0/1；缺省实体默认 0）", example = "1")
	public Integer auto_play;

	@Schema(description = "播放间隔（秒；缺省实体默认 3）", example = "3")
	public Integer play_interval;

	@Schema(description = "自动关闭（0/1；缺省实体默认 0）", example = "0")
	public Integer auto_close;

	@Schema(description = "关闭延时（秒；缺省实体默认 10）", example = "10")
	public Integer close_delay;

	@Schema(description = "审核备注（**创建时读取但不落库**（服务未 set auditRemark），响应恒 null）")
	public String audit_remark;

	@Schema(description = "排序（缺省实体默认 0）", example = "0")
	public Integer sort;

	@Schema(description = "统计代码（可选字符串）")
	public String tracking_code;
}
