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
import java.util.List;

/**
 * 仅 OpenAPI 文档；注册会员结果行（MemberAccountService.toCreatMemberH5ResultMap = mapMembersTable 29 键；
 * **非 h5app 或 auth_type=wxapp 分支的 data**；h5 手机注册分支 data={token:JWT 或 false}）。
 * 已有会员（含导入会员转正）复用 user_id；新会员 INSERT members/members_info/wechat 关联。
 */
@Schema(name = "MembersFrontMemberCreateResult", description = "注册结果会员行 29 键（含 region_mobile）")
public class MembersFrontMemberCreateResultDoc {

	@Schema(description = "会员 user_id", example = "1")
	public Long user_id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "会员卡等级 ID", example = "1")
	public Long grade_id;

	@Schema(description = "手机号（datapass 阻断时脱敏）", example = "13800138000")
	public String mobile;

	@Schema(description = "带区号手机号（注册结果保留，区别会员详情端移除）", nullable = true)
	public String region_mobile;

	@Schema(description = "手机国家码", example = "86")
	public String mobile_country_code;

	@Schema(description = "用户卡号", example = "")
	public String user_card_code;

	@Schema(description = "线下卡号", example = "")
	public String offline_card_code;

	@Schema(description = "邀请人 ID（缺省 0）", example = "0")
	public Long inviter_id;

	@Schema(description = "来源（缺省 default）", example = "default")
	public String source_from;

	@Schema(description = "来源 ID", example = "0")
	public Long source_id;

	@Schema(description = "监控 ID", example = "0")
	public Long monitor_id;

	@Schema(description = "最近来源 ID", example = "0")
	public Long latest_source_id;

	@Schema(description = "最近监控 ID", example = "0")
	public Long latest_monitor_id;

	@Schema(description = "公众号 appid", example = "")
	public String authorizer_appid;

	@Schema(description = "是否使用积分（boolean）", example = "false")
	public Boolean use_point;

	@Schema(description = "小程序 appid", example = "")
	public String wxa_appid;

	@Schema(description = "支付宝 appid", example = "")
	public String alipay_appid;

	@Schema(description = "创建时间（Unix 秒；缺省 0）", example = "1700000000")
	public Long created;

	@Schema(description = "更新时间（Unix 秒；缺省 0）", example = "1700000000")
	public Long updated;

	@Schema(description = "是否禁用（boolean）", example = "false")
	public Boolean disabled;

	@Schema(description = "备注", example = "")
	public String remarks;

	@Schema(description = "第三方数据（JSON 字符串）", example = "")
	public String third_data;

	@Schema(description = "注册门店（**覆盖为门店名称字符串**；无门店 → 空串）", example = "总店")
	public String reg_distributor;

	@Schema(description = "注册导购", example = "")
	public String reg_salesperson;

	@Schema(description = "首购导购", example = "")
	public String fp_salesperson;

	@Schema(description = "是否有首购（boolean）", example = "false")
	public Boolean has_fp;

	@Schema(description = "是否成为好友（boolean）", example = "false")
	public Boolean is_become_friend;

	@Schema(description = "操作门店 ID（缺省 0）", example = "0")
	public Integer op_distributor;
}
