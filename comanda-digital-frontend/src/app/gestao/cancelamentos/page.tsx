import { access } from "../../../access";
import { Retry } from "../../../retry";
import { Workstation } from "../../../operations/workstation";

export default async function Page() {
  const user=await access("gestao");
  return user?<Workstation area="cancelamentos" user={user}/>:<Retry/>;
}
