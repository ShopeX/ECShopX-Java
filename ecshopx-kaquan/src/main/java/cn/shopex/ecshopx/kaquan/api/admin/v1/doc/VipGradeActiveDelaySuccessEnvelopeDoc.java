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

package cn.shopex.ecshopx.kaquan.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；主动延期付费会员成功信封（标准 ApiResult，VipGradeController.receiveMemberCard）。
 * data 固定 {status:true}。副作用（逐行，无事务注解）：插入 vip_grade_order（price=0、order_status=DONE、source_type=admin、
 * card_type={day,desc:"后台手动赠送N天",name:"custom",price:0}、discount 取等级 privileges）；
 * 应用会员付费等级关系（addMemberVipGrade）；Redis Set MemberCard:{companyId}:{vip_type}:{yyyyMMdd(Asia/Shanghai)} 加入 userId；
 * 类级 @ShopLog 写操作员日志。
 */
@Schema(name = "VipGradeActiveDelaySuccessEnvelope")
public class VipGradeActiveDelaySuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "延期结果")
	public VipGradeActiveDelayDataDoc data;

	@Schema(name = "VipGradeActiveDelayData")
	public static class VipGradeActiveDelayDataDoc {

		@Schema(description = "固定 true", example = "true")
		public Boolean status;
	}
}