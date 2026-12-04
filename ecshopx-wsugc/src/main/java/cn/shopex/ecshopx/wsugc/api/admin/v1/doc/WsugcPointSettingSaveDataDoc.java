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


package cn.shopex.ecshopx.wsugc.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；保存积分设置成功 data（**最后处理键的行 5 键 id/type/keyname/value/company_id + message**；setting 空对象已被 422 拦截故恒有行）。
 * message 按 type：official → 官方账号设置成功；point → 积分行为已开启/已关闭（point_enable==1）；video → 会员视频上传已开启/已关闭；contentCheck → 第三方审核对接已开启/已关闭；其他 → 保存设置成功。
 */
@Schema(name = "WsugcPointSettingSaveData")
public class WsugcPointSettingSaveDataDoc {

	@Schema(description = "最后处理设置行 id", example = "1")
	public Long id;

	@Schema(description = "类型（effectiveType）", example = "point")
	public String type;

	@Schema(description = "最后处理的键名", example = "point_max_day")
	public String keyname;

	@Schema(description = "落库值（String 化）", example = "100")
	public String value;

	@Schema(description = "公司 id", example = "1")
	public Long company_id;

	@Schema(description = "结果文案（按 type 分支，见类说明）", example = "积分行为已开启")
	public String message;
}
