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

package cn.shopex.ecshopx.kaquan.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 用户付费会员状态成功信封（标准 ApiResult，front VipGradeController.getUserVipGrade）。
 * 证据：{@code VipGradeUserVipGradeGetService.userVipGradeGet(companyId, userId, false)}——**data 多形态**：
 * ①无任何等级配置且无持有记录 → {is_open:false,is_vip:false,is_had_vip:false}（3 键）；
 * ②有等级配置但未持有 → 首个启用等级配置行（vip_grade_id/lv_type/grade_name/guide_title/background_pic_url/discount）
 * + is_open=true + is_vip=false + is_had_vip=false（9 键；无启用等级时仅 {is_open:false,discount:0,is_vip:false,is_had_vip:false}）；
 * ③持有有效记录（end_date>now）→ 优先 svip 行否则首行：vip_grade_id/vip_type/end_date（epoch Long）/end_time（**yyyy-MM-dd**）/
 * day（剩余天数向上取整）/valid/lv_type/is_had_vip=true/is_vip/is_open + 模板命中补 discount/grade_name/guide_title/background_pic_url
 * （模板缺失 → valid=false 且无这 4 键）；
 * ④**控制器 is_open 非 true/1 时改写 data={grade_name:""}（单键）**。
 * 失败：claims 缺失/user_id 非正/company 缺陷/手机号全空 → 嵌入 422 获取会员信息失败，信息有误。只读。
 */
@Schema(name = "KaquanFrontUserVipSuccessEnvelope")
public class KaquanFrontUserVipSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "会员状态（形态见类注释；键均按分支条件出现）")
	public KaquanFrontUserVipDataDoc data;

	@Schema(name = "KaquanFrontUserVipData", description = "用户付费会员状态（并集 14 键；各分支子集见 description）")
	public static class KaquanFrontUserVipDataDoc {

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
}