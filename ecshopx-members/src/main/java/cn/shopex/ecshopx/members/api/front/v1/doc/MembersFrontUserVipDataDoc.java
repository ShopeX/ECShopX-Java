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

package cn.shopex.ecshopx.members.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；付费会员状态并集（VipGradeUserVipGradeGetService.userVipGradeGet 四分支并集 14 键）。
 * 重建自同源 kaquan KaquanFrontUserVipData（members 无 kaquan 依赖）；各分支子集：无配置 3 键 {is_open,is_vip,is_had_vip}/
 * 配置行 9 键/持有行 14 键（优先 svip）/空形态 {is_vip:false}；键随分支出现。
 */
@Schema(name = "MembersFrontUserVipData", description = "用户付费会员状态（并集 14 键；分支子集见类注释）")
public class MembersFrontUserVipDataDoc {

	@Schema(description = "付费功能是否开启（布尔；控制器判非 true/1 → data 改写 {grade_name:\"\"}）", example = "true")
	public Boolean is_open;

	@Schema(description = "当前是否有效付费会员（布尔）", example = "false")
	public Boolean is_vip;

	@Schema(description = "是否持有付费记录（布尔；无配置/未持有分支存在）", example = "false")
	public Boolean is_had_vip;

	@Schema(description = "等级 ID（配置行/持有行；缺省 0；**is_open 关闭改写形态恒空串**）", example = "1")
	public Object vip_grade_id;

	@Schema(description = "等级类型（配置行 lv_type：vip/svip）", example = "vip")
	public String lv_type;

	@Schema(description = "持有记录类型（持有行 vip_type：vip/svip）", example = "svip")
	public String vip_type;

	@Schema(description = "等级名称（配置行/持有行模板命中；关闭改写形态恒空串）", example = "黄金会员")
	public String grade_name;

	@Schema(description = "购买引导文本（模板值）", nullable = true)
	public String guide_title;

	@Schema(description = "会员卡背景图（模板值）", nullable = true)
	public String background_pic_url;

	@Schema(description = "折扣（privileges.discount 数值；无 → 0）", example = "0")
	public Integer discount;

	@Schema(description = "到期时间（epoch 秒，Long；持有行）", example = "1783526400")
	public Long end_date;

	@Schema(description = "到期日期（**yyyy-MM-dd 字符串**，系统时区；持有行）", example = "2026-07-08")
	public String end_time;

	@Schema(description = "剩余天数（ceil((end−now)/86400)；已到期 0；持有行）", example = "30")
	public Long day;

	@Schema(description = "持有记录是否有效（day>0 且模板命中；持有行）", example = "true")
	public Boolean valid;
}
